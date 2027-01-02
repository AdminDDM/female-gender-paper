#!/usr/bin/env bash
set -euo pipefail
server=$(realpath "${1:?Expanded official Paper 1.18.2 directory}")
javac=${JAVA_HOME:+$JAVA_HOME/bin/}javac; jar=${JAVA_HOME:+$JAVA_HOME/bin/}jar
cd "$(dirname "$0")"
rm -rf build/classes;mkdir -p build/classes dist
cp=$(find "$server/versions" "$server/libraries" -type f -name '*.jar' | paste -sd:)
"$javac" --release 17 -proc:none -cp "$cp" -d build/classes $(find src/main/java -name '*.java')
"$jar" cf dist/female-gender-paper-0.1.5-paper-leaf-1.18-1.21.jar -C build/classes . -C src/main/resources . -C .. LICENSE
