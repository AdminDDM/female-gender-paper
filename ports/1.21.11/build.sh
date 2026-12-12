#!/usr/bin/env bash
set -euo pipefail
paper=$(realpath "${1:?Pass the path to the Paper 1.21.11 build 132 server JAR}")
echo '5ffef465eeeb5f2a3c23a24419d97c51afd7dbb4923ff42df9a3f58bba1ccfba  '"$paper" | sha256sum -c
java=${JAVA_HOME:+$JAVA_HOME/bin/}java
javac=${JAVA_HOME:+$JAVA_HOME/bin/}javac
jar=${JAVA_HOME:+$JAVA_HOME/bin/}jar
cd "$(dirname "$0")"
mkdir -p build/paper build/classes dist
pushd build/paper >/dev/null
"$java" -Dpaperclip.patchonly=true -jar "$paper"
popd >/dev/null
classpath="$(find build/paper/versions build/paper/libraries -type f -name '*.jar' | paste -sd:)"
"$javac" --release 21 -proc:none -cp "$classpath" -d build/classes $(find src/main/java -name '*.java')
"$jar" cf dist/female-gender-paper-0.1.2-paper-1.21.11.jar -C build/classes . -C src/main/resources . -C "../.." LICENSE
