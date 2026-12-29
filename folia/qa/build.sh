#!/usr/bin/env bash
set -euo pipefail
server=$(realpath "${1:?Expanded Folia 1.20.1 server directory}")
javac=${JAVA_HOME:+$JAVA_HOME/bin/}javac; jar=${JAVA_HOME:+$JAVA_HOME/bin/}jar
cd "$(dirname "$0")"
rm -rf classes;mkdir -p classes
classpath=$(find "$server/versions" "$server/libraries" -name '*.jar' | paste -sd:)
"$javac" --release 17 -proc:none -cp "$classpath" -d classes FgmQA.java
cat > classes/plugin.yml <<YAML
name: FgmQA
version: 1.0
main: qa.FgmQA
api-version: 1.20
folia-supported: true
commands:
  fgmqa:
    description: test only region setup
YAML
"$jar" cf FgmQA.jar -C classes .
