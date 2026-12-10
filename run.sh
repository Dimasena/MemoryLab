#!/bin/sh
cd "$(dirname "$0")" || exit 1
rm -rf out
javac --release 17 -encoding UTF-8 -d out $(find src -name '*.java') && java -cp out main.Main
