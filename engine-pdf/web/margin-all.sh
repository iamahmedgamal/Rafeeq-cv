#!/bin/sh
# usage: margin-all.sh [regex]   runs margincheck once per case, one case at a time.
# The case directory comes from cases.mjs, which is the single place that decides it (CASES env, default web/cases).
# Results are collected in a temporary directory this script owns; no gate reads that directory, so it is not a build
# input. Zero cases is a failure: the old version printed "margin cases done: 0" and passed, which is how a sweep over
# nothing reported green.
cd "$(dirname "$0")" || exit 1
CASES=$(node -e "import('./cases.mjs').then(m => console.log(m.CASES)).catch(e => { console.error('margin-all: cases.mjs did not load: ' + e.message); process.exit(1); })") || exit 1
export CASES
if [ ! -d "$CASES" ]; then echo "margin-all: case directory missing: $CASES"; exit 1; fi
cases=$(ls "$CASES" | grep -c 'resolved\.json$')
if [ "$cases" -eq 0 ]; then echo "margin-all: no resolved cases in $CASES"; exit 1; fi
out=$(mktemp -d); trap 'rm -rf "$out"' EXIT
n=0
for f in $(ls "$CASES" | grep 'resolved\.json$' | sed 's/\.resolved\.json//' | grep -E "${1:-.}"); do
  n=$((n+1)); ONLY=$f node margincheck.mjs > "$out/$f.txt" 2>&1 || true
done
bad=$(grep -L 'MARGINS OK' "$out"/*.txt 2>/dev/null | wc -l)
if [ "$bad" -ne 0 ]; then
  for f in $(grep -L 'MARGINS OK' "$out"/*.txt 2>/dev/null); do echo "margin-all: CASE FAILED $(basename "$f" .txt)"; cat "$f"; done
  echo "margin-all: $bad of $n cases failed"; exit 1
fi
# The denominator is computed, never taken from the gate's own successes: a render that threw used to be skipped silently,
# so a short count looked like a complete sweep. expected = cases x looks x 3 margin modes x 2 fit modes.
looks=$(printf '%s' "${TPLS:-clean-1,classic-1,compact-1}" | awk -F, '{print NF}')
expected=$((n * looks * 3 * 2))
actual=$(cat "$out"/*.txt | grep -o 'MARGINS OK ([0-9]*' | grep -o '[0-9]*' | awk '{s+=$1} END {print s+0}')
echo "margin renders: expected $expected ($n cases x $looks looks x 3 margins x 2 fits), actual $actual"
if [ "$actual" -ne "$expected" ]; then echo "margin-all: RENDER COUNT MISMATCH: expected $expected, got $actual; a render did not happen and the sweep is short"; exit 1; fi
cat "$out"/*.txt | sort -u | grep -o 'body min bottom [0-9.]* mm\|footer min bottom [0-9.]* mm\|top ink min [0-9.]* mm' | sort -u
echo "margin cases done: $n"
