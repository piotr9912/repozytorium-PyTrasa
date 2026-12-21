#!/bin/bash
set -eu
cd "$(dirname "$0")"
bash deps.sh
python3 lessons/build.py
javac -encoding UTF-8 -cp 'out/deps/*' -d testclasses Deck.java Test.java
java -ea -cp 'testclasses:out/deps/*' pl.piotr.pytrasa.Test
python3 test_cards.py
python3 test_server.py
