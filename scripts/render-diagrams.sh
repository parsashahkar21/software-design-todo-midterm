#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$PWD"
mkdir -p build/diagrams
for source in docs/uml/*.tex docs/domain/rendered/*.tex; do
  [[ "$(basename "$source")" == "diagram-style.tex" ]] && continue
  name="$(basename "$source" .tex)"
  TEXINPUTS="$ROOT/docs/uml:" pdflatex -interaction=nonstopmode -halt-on-error -output-directory="$ROOT/build/diagrams" "$source" > "$ROOT/build/diagrams/$name.compile.log" || { tail -40 "$ROOT/build/diagrams/$name.compile.log"; exit 1; }
  cp "$ROOT/build/diagrams/$name.pdf" "$(dirname "$source")/$name.pdf"
done
