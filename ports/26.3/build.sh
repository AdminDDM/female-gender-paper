#!/usr/bin/env bash
set -euo pipefail
paper=$(realpath "${1:?Pass the path to the Paper 26.3 build 273 server JAR}")
echo '2279e4e07120679c8847eee24565b37494b8189b7fd9f33767a3757f2f041364  '"$paper" | sha256sum -c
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
"$jar" cf dist/female-gender-paper-0.1.2-paper-26.3.jar -C build/classes . -C src/main/resources . -C "../.." LICENSE

