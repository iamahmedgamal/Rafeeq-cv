#!/bin/sh
# Runs every gate and propagates each one's status. Three rules, all learned from a sweep that reported green over zero
# renders: a missing case directory is a hard failure with the path named (cases.mjs), a gate that examined nothing
# fails (every gate has its own zero-render guard), and no output is truncated - a crash prints its own error instead of
# the last three lines of a stack trace.
#   ALLGATES_GATES="a.mjs b.mjs" limits the gate list (for a quick proof run); default is every gate.
#   Classification is by exit code, never by wording: 0 pass, 77 skip (the gate examined nothing), anything else fail.
#   A gate that skips must exit 77 so a sentence containing the word "skipped" can never be counted as a skip.
#   SKIP_MARGIN=1 skips the per-case margin sweep.
cd "$(dirname "$0")" || exit 1
# Dependencies first. The gates are Node ESM that import three packages this tree does not vendor, so on a fresh copy
# every gate dies at module load with a stack trace, which reads like a gate failure instead of a setup problem. Name it.
missing=''
for pkg in @myriaddreamin/typst.ts @myriaddreamin/typst-ts-web-compiler pdfjs-dist; do
  [ -d "node_modules/$pkg" ] || missing="$missing $pkg"
done
if [ -n "$missing" ]; then
  echo "DEPENDENCIES MISSING:$missing"
  echo "  Install them first: cd engine-pdf/web && npm ci   (package-lock.json pins the versions)"
  echo "  Nothing was run, so nothing here is a pass or a failure."
  echo "ALLGATES FAILED"; exit 1
fi
export TEMPLATE_ALLOW_UNLOCKED=1
fail=0
out=$(mktemp)
node cases.mjs > "$out" 2>&1 || { echo "FAILED: cases.mjs preflight"; cat "$out"; rm -f "$out"; echo "ALLGATES FAILED"; exit 1; }
tail -1 "$out"
gates=${ALLGATES_GATES:-"headcheck.mjs groupcheck.mjs casecheck.mjs rawcheck.mjs datecheck.mjs pagecheck.mjs framecheck.mjs inkcheck.mjs textcontrast.mjs photogate.mjs railcheck.mjs panelcheck.mjs font-guard-test.mjs markgate.mjs caseparity.mjs"}
# One look at a time. A gate that renders all three default looks in one process holds three looks of PDFs and rasters at
# once: headcheck at 36 cases x 3 looks was killed by the kernel at ~79 s and 1.9 GB on a small box (exit 137), so the
# default sweep could not complete there. Chunking per look caps the ceiling at one look and makes the sweep safe to run
# beside someone else s work. Same renders, same gates, smaller peak.
templates=${ALLGATES_TPLS:-"clean-1 classic-1 compact-1"}
runs=0; tfail=0; pass=0; skips=0; fails=0
for t in $templates; do
  echo "== template $t"
  lookpass=0
  for g in $gates; do
    printf '== %s [%s]: ' "$g" "$t"; runs=$((runs+1))
    TPLS="$t" node "$g" > "$out" 2>&1; rc=$?
    case "$rc" in
      0)  pass=$((pass+1)); lookpass=$((lookpass+1)); tail -1 "$out" ;;
      77) skips=$((skips+1)); tail -1 "$out" ;;
      *)  echo "FAILED (exit $rc)"; cat "$out"; fail=1; tfail=$((tfail+1)); fails=$((fails+1)) ;;
    esac
  done
  # A look judged by nothing is not a green look. If every gate skipped it, the run fails and says so.
  if [ "$lookpass" -eq 0 ]; then echo "== template $t: EVERY GATE SKIPPED, this look was not examined"; fail=1; tfail=$((tfail+1)); fi
  echo "== template $t: $tfail of $runs gate runs failed so far"
done
echo "== gate runs: $runs across $templates, passed $pass, skipped $skips, failed $fails"
if [ "${SKIP_MARGIN:-0}" != "1" ]; then
  printf '== margin-all.sh: '
  if ./margin-all.sh > "$out" 2>&1; then tail -2 "$out"; else echo "FAILED"; cat "$out"; fail=1; fi
fi
rm -f "$out"
if [ $fail -eq 0 ]; then echo ALLDONE; exit 0; fi
echo "ALLGATES FAILED"; exit 1
