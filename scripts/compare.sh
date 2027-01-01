#!/usr/bin/env bash
# Run the committed initial phase and the current version under the same environment.
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$PWD"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
mkdir "$TMP/initial"
git archive phase/02-initial | tar -x -C "$TMP/initial"
(cd "$TMP/initial" && ./scripts/test.sh) | tee "$TMP/initial.log"
./scripts/test.sh | tee "$TMP/final.log"
grep '^PASS US\|^PASS CLI\|^PASS [0-9]' "$TMP/initial.log" > "$TMP/initial.summary"
grep '^PASS US\|^PASS CLI\|^PASS [0-9]' "$TMP/final.log" > "$TMP/final.summary"
diff -u "$TMP/initial.summary" "$TMP/final.summary"
diff -u "$TMP/initial/build/cli-transcript.txt" "$ROOT/build/cli-transcript.txt"
echo "PASS behavior parity: all 12 stories, assertion count and CLI transcript match"
