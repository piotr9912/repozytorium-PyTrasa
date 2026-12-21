import server, io, os, threading, json, urllib.error

os.environ.update(TUTOR_TOKEN="a" * 32, OPENAI_MODEL="test", OPENAI_API_KEY="fake")


def mock(req, timeout):
    assert json.loads(req.data)["input"] == "Python"
    return io.BytesIO(b'{"output":[{"content":[{"type":"output_text","text":"OK"}]}]}')


server.urlopen = mock
with server.HTTPServer(("127.0.0.1", 0), server.Handler) as s:
    threading.Thread(target=s.serve_forever, daemon=True).start()
    for key, status in [("bad", 401), ("a" * 32, 200), ("a" * 32, 429)]:
        r = server.Request(
            "http://127.0.0.1:%d/ask" % s.server_port,
            b'{"question":"Python"}',
            headers={"Authorization": "Bearer " + key},
        )
        try:
            with urllib.request.urlopen(r) as f:
                assert status == f.status and json.load(f)["answer"] == "OK"
        except urllib.error.HTTPError as e:
            assert e.code == status
    s.shutdown()
