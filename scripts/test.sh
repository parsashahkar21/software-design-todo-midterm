#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
./scripts/build.sh
if [[ -n "${JAVA_HOME:-}" ]]; then JAVA="$JAVA_HOME/bin/java"; JAVAC="$JAVA_HOME/bin/javac"; else JAVA=java; JAVAC=javac; fi
mkdir -p build/test-classes
find src/test/java -name '*.java' -print | LC_ALL=C sort > build/tests.txt
"$JAVAC" --release 17 -encoding UTF-8 -Xlint:all -cp build/classes -d build/test-classes @build/tests.txt
"$JAVA" -cp build/classes:build/test-classes ir.todo.AcceptanceTest build/cli-transcript.txt
"$JAVA" -cp build/classes:build/test-classes ir.todo.RepositoryTest
