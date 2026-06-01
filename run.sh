#!/usr/bin/env bash
set -euo pipefail
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out src/termProject/*.java
cp -R resources/* out/
java -cp out termProject.Main
