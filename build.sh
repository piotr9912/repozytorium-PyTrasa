#!/bin/bash
set -eu
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME}"
B="$ANDROID_HOME/build-tools/35.0.0"
J="$ANDROID_HOME/platforms/android-35/android.jar"
bash deps.sh
python3 lessons/build.py
cp Apache-2.0.txt THIRD-PARTY.txt out/assets/
mkdir -p out/classes
find out/classes -name '*.class' -delete
javac --release 8 -encoding UTF-8 -cp "$J:out/deps/*" -d out/classes Main.java Deck.java School.java Glasses.java AudioLesson.java Materials.java
java -cp out/r8.jar com.android.tools.r8.D8 --min-api 29 --lib "$J" --output out out/deps/*.jar $(find out/classes -name '*.class')
"$B/aapt2" compile --dir res -o out/res.zip
"$B/aapt2" link -A out/assets -I "$J" --manifest AndroidManifest.xml -o out/base.apk out/res.zip
(cd out && zip -q base.apk classes*.dex; if [ "${SIM:-0}" = 0 ];then zip -qr base.apk lib;fi)
"$B/zipalign" -f 4 out/base.apk out/aligned.apk
if [ ! -f out/test.jks ]; then keytool -genkeypair -keystore out/test.jks -storepass android -alias debug -keyalg RSA -validity 3650 -dname CN=PyTrasa; fi
"$B/apksigner" sign --ks out/test.jks --ks-pass pass:android --out out/PyTrasa.apk out/aligned.apk
"$B/apksigner" verify --verbose out/PyTrasa.apk
