"""Run only on this project's own exercise sources."""

from pathlib import Path
import contextlib, io, json, sqlite3
from collections import Counter
import numpy, pandas

rows = json.loads(Path("out/assets/deck.json").read_text())
assert len(rows) == 500
assert len(set(tuple(r["q"]) for r in rows)) == 500
db = sqlite3.connect(":memory:")
db.executescript("""
CREATE TABLE tx(amount INTEGER, ccy TEXT, fee INTEGER);
INSERT INTO tx VALUES (5,'EUR',1),(10,'EUR',0),(15,'PLN',NULL),(-10,'USD',2);
CREATE TABLE rates(ccy TEXT PRIMARY KEY);
INSERT INTO rates VALUES ('EUR'),('PLN');
""")
result = Counter()
terms = [line.split("|") for line in Path("lessons/terms.txt").read_text().splitlines()]
for i, r in enumerate(rows):
    assert len(r["q"]) == len(r["why"]) == 2 and all(r["q"] + r["why"])
    if r["t"] == 1:
        assert db.execute(r["code"]).fetchall() == [(int(r["a"]),)], i
        result["sql"] += 1
    elif r["code"]:
        f = io.StringIO()
        with contextlib.redirect_stdout(f):
            exec(r["code"], {})
        assert float(f.getvalue()) == int(r["a"]), i
        result["python"] += 1
    elif r["options"]:
        for lang in range(2):
            opts = r["options"][lang]
            assert len(set(opts)) == len(opts)
            chosen = opts[int(r["a"]) - 1]
            term = next(t for t in terms if r["why"][lang].startswith(t[1] + " "))
            if len(opts) == 2:
                assert (term[1] in r["q"][lang]) == (chosen in ["Tak", "True"])
            else:
                assert chosen in (term[1], term[2 + lang], term[4 + lang])
        result["choices"] += 1
    else:
        assert r["t"] == 13 and not r["a"]
        result["interview"] += 1
assert result == dict(sql=60, python=190, choices=235, interview=15)
print(result)
