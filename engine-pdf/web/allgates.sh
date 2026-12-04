#!/bin/sh
cd "$(dirname "$0")" || exit 1; export TEMPLATE_ALLOW_UNLOCKED=1
for g in headcheck groupcheck casecheck rawcheck datecheck pagecheck; do node $g.mjs 2>&1 | grep -v deprec | tail -3; done
node font-guard-test.mjs 2>&1 | grep -v deprec | tail -2
./margin-all.sh 2>&1 | tail -5
echo ALLDONE
