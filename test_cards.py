import subprocess, base64, sys, sqlite3
rows=subprocess.check_output(['java','-cp','testclasses','pl.piotr.pytrasa.Test']).splitlines()
assert len(rows)==40
db=sqlite3.connect(':memory:')
db.executescript("""
CREATE TABLE tx(amount INTEGER, ccy TEXT, fee INTEGER);
INSERT INTO tx VALUES (5,'EUR',1),(10,'EUR',0),(15,'PLN',NULL),(-10,'USD',2);
CREATE TABLE rates(ccy TEXT PRIMARY KEY);
INSERT INTO rates VALUES ('EUR'),('PLN');
""")
for i,row in enumerate(rows):
    expected,source=row.split()
    source=base64.b64decode(source).decode()
    if 20<=i<32:
        assert db.execute(source).fetchall()==[(int(expected),)],source
    else:
        assert float(subprocess.check_output([sys.executable,'-c',source]))==int(expected),source
print('40/40 (28 Python, 12 SQLite)')
