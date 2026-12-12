#!/usr/bin/env bash
set -euo pipefail
paper=$(realpath "${1:?Pass the path to the Paper 26.1.2 build 74 server JAR}")
echo '1d70b1dab9cf4a6de615209a536f3a45a2186240253c428213ce2188ab95e5f7  '"$paper" | sha256sum -c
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
"$jar" cf dist/female-gender-paper-0.1.0-paper-26.1.2.jar -C build/classes . -C src/main/resources . -C "." LICENSE
