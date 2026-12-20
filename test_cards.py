import subprocess,base64,sys
rows=subprocess.check_output(['java','-cp','testclasses','pl.piotr.pytrasa.Test']).splitlines()
assert len(rows)==10
for row in rows:
    expected,source=row.split()
    assert subprocess.check_output([sys.executable,'-c',base64.b64decode(source).decode()]).strip()==expected
print('10/10')
