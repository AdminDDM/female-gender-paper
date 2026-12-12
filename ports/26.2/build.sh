#!/usr/bin/env bash
set -euo pipefail
paper=$(realpath "${1:?Pass the path to the Paper 26.2 build 135 server JAR}")
echo 'ef3dbc68b013deafdbbee3bebf1ba351671ebcda94a8f136809b7532d5ba2fe1  '"$paper" | sha256sum -c
java=${JAVA_HOME:+$JAVA_HOME/bin/}java
javac=${JAVA_HOME:+$JAVA_HOME/bin/}javac
jar=${JAVA_HOME:+$JAVA_HOME/bin/}jar
cd "$(dirname "$0")"
mkdir -p build/paper build/classes dist
pushd build/paper >/dev/null
"$java" -Dpaperclip.patchonly=true -jar "$paper"
popd >/dev/null
classpath="$(find build/paper/versions build/paper/libraries -type f -name '*.jar' | paste -sd:)"
"$javac" --release 25 -proc:none -cp "$classpath" -d build/classes $(find src/main/java -name '*.java')
"$jar" cf dist/female-gender-paper-0.1.1-paper-26.2.jar -C build/classes . -C src/main/resources . -C "../.." LICENSE

