#!/usr/bin/env bash
set -euo pipefail
server=$(realpath "${1:?Expanded official Leaf/Paper 26.1.2 directory}")
javac=${JAVA_HOME:+$JAVA_HOME/bin/}javac; jar=${JAVA_HOME:+$JAVA_HOME/bin/}jar
cd "$(dirname "$0")"; rm -rf build/modern-classes;mkdir -p build/modern-classes dist
cp=$(find "$server/versions" "$server/libraries" -type f -name '*.jar' | paste -sd:)
"$javac" --release 25 -proc:none -cp "$cp" -d build/modern-classes $(find ../folia/src/main/java ../folia/src/modern/java -name '*.java')
cat > build/modern-classes/plugin.yml <<YAML
name: FemaleGenderPaper
prefix: Female Gender Paper
version: '0.1.5'
main: rolano.bridge.ModernGenderBridge
api-version: '26.1.2'
folia-supported: true
author: rolano
website: https://github.com/AdminDDM/female-gender-paper
description: Syncs Female Gender Mod profiles and supports PatPatFGM Support.
softdepend: [PatPatPlugin]
YAML
"$jar" cf dist/female-gender-paper-0.1.5-leaf-26.x.jar -C build/modern-classes . -C .. LICENSE
