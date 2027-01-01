#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -n "${JAVA_HOME:-}" ]]; then JAVAC="$JAVA_HOME/bin/javac"; else JAVAC=javac; fi
mkdir -p build/classes
find src/main/java -name '*.java' -print | LC_ALL=C sort > build/sources.txt
"$JAVAC" --release 17 -encoding UTF-8 -Xlint:all -d build/classes @build/sources.txt
