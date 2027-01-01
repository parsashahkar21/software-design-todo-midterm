#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../docs/report"
mkdir -p ../../build/report
for pass in 1 2; do
  xelatex -interaction=nonstopmode -halt-on-error -output-directory=../../build/report report.tex > ../../build/report/report.compile.log || { tail -45 ../../build/report/report.compile.log; exit 1; }
done
cp ../../build/report/report.pdf report.pdf
