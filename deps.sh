#!/bin/bash
set -eu
mkdir -p out/deps
cd out/deps
M=https://repo.maven.apache.org/maven2
fetch(){ if [ ! -s "$1" ];then curl -fsSL "$2" -o "$1";fi; }
fetch pdf.aar "$M/com/tom-roush/pdfbox-android/2.0.27.0/pdfbox-android-2.0.27.0.aar"
fetch rok.aar https://maven.rokid.com/repository/maven-public/com/rokid/cxr/client-l/1.0.1/client-l-1.0.1.aar
fetch gson-2.10.1.jar "$M/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"
fetch kotlin-stdlib-2.1.0.jar "$M/org/jetbrains/kotlin/kotlin-stdlib/2.1.0/kotlin-stdlib-2.1.0.jar"
fetch ../r8.jar https://dl.google.com/dl/android/maven2/com/android/tools/r8/8.9.35/r8-8.9.35.jar
sha256sum -c ../../checksums
for a in pdf rok; do unzip -p "$a.aar" classes.jar > "$a.jar"; done
unzip -qo pdf.aar 'assets/*' -d ..
unzip -qo rok.aar 'jni/*' -d ..
mkdir -p ../lib
cp -r ../jni/* ../lib/
