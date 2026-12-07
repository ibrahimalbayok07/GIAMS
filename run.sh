#!/bin/sh
# Compiles and starts GIAMS. Use: ./run.sh            (GUI)
#                                 ./run.sh --console  (text menu)
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java") || exit 1
java -cp out giams.GIAMS "$@"
