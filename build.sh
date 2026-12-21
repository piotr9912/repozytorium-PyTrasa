#!/bin/bash
set -eu
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME}"
B="$ANDROID_HOME/build-tools/35.0.0"
J="$ANDROID_HOME/platforms/android-35/android.jar"
mkdir -p out/classes
javac --release 8 -encoding UTF-8 -cp "$J" -d out/classes Main.java Cards.java AudioLesson.java
"$B/d8" --min-api 29 --lib "$J" --output out $(find out/classes -name '*.class')
"$B/aapt2" compile --dir res -o out/res.zip
"$B/aapt2" link -I "$J" --manifest AndroidManifest.xml -o out/base.apk out/res.zip
(cd out && zip -q base.apk classes.dex)
"$B/zipalign" -f 4 out/base.apk out/aligned.apk
if [ ! -f out/test.jks ]; then keytool -genkeypair -keystore out/test.jks -storepass android -alias debug -keyalg RSA -validity 3650 -dname CN=PyTrasa; fi
"$B/apksigner" sign --ks out/test.jks --ks-pass pass:android --out out/PyTrasa.apk out/aligned.apk
"$B/apksigner" verify --verbose out/PyTrasa.apk
