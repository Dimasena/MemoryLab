#!/bin/sh
cd "$(dirname "$0")" || exit 1
rm -rf out-test
javac --release 17 -encoding UTF-8 -d out-test $(find src test -name '*.java') && java -cp out-test LogicTests
