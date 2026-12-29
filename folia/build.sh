#!/usr/bin/env bash
set -euo pipefail
legacy=$(realpath "${1:?Expanded Folia 1.20.1 server directory}")
modern=$(realpath "${2:?Expanded Folia 26.1.2 server directory}")
javac=${JAVA_HOME:+$JAVA_HOME/bin/}javac; jar=${JAVA_HOME:+$JAVA_HOME/bin/}jar
cd "$(dirname "$0")"
for target in legacy modern; do
 dir=$legacy; release=17; api=1.20; main=FoliaGenderBridge; output=1.20-1.21; extra=()
 if [[ $target == modern ]];then dir=$modern; release=25; api=26.1.2; main=ModernGenderBridge; output=26.x; mapfile -t extra < <(find src/modern/java -name '*.java');fi
 rm -rf "build/$target/classes";mkdir -p "build/$target/classes" dist
 classpath=$(find "$dir/versions" "$dir/libraries" -type f -name '*.jar' | paste -sd:)
 "$javac" --release "$release" -proc:none -cp "$classpath" -d "build/$target/classes" $(find src/main/java -name '*.java') "${extra[@]}"
 cat > "build/$target/classes/plugin.yml" <<YAML
name: FemaleGenderPaper
prefix: Female Gender Paper
version: '0.1.4'
main: rolano.bridge.$main
api-version: '$api'
folia-supported: true
author: rolano
website: https://github.com/AdminDDM/female-gender-paper
description: Syncs Female Gender Mod profiles and supports PatPatFGM Support.
softdepend: [PatPatPlugin]
YAML
 "$jar" cf "dist/female-gender-paper-0.1.4-folia-$output.jar" -C "build/$target/classes" . -C .. LICENSE
done
