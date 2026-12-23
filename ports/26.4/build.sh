#!/usr/bin/env bash
set -euo pipefail
paper=$(realpath "${1:?Pass the Paper 26.4 build 71 or 26.4.1 build 84 server JAR}")
sha=$(sha256sum "$paper" | cut -d' ' -f1)
case "$sha" in
  78efd34434bddbce82c796b2a5829ecebe1a7ef96260ecb66d380e0da5c69ddd) version=26.4 ;;
  bebf90531d8c868288a0b820c37180f4d19fdfa382966ffcbf8fecf3db9641f7) version=26.4.1 ;;
  *) echo 'Unverified Paper build. Use 26.4 #71 or 26.4.1 #84.' >&2; exit 1 ;;
esac
java=${JAVA_HOME:+$JAVA_HOME/bin/}java
javac=${JAVA_HOME:+$JAVA_HOME/bin/}javac
jar=${JAVA_HOME:+$JAVA_HOME/bin/}jar
cd "$(dirname "$0")"
build="build/$version"
mkdir -p "$build/paper" "$build/classes" dist
pushd "$build/paper" >/dev/null
"$java" -Dpaperclip.patchonly=true -jar "$paper"
popd >/dev/null
classpath="$(find "$build/paper/versions" "$build/paper/libraries" -type f -name '*.jar' | paste -sd:)"
"$javac" --release 25 -proc:none -cp "$classpath" -d "$build/classes" $(find src/main/java -name '*.java')
"$jar" cf dist/female-gender-paper-0.1.3-paper-26.4-26.4.1.jar -C "$build/classes" . -C src/main/resources . -C "../.." LICENSE
