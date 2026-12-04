#!/bin/sh
# usage: margin-all.sh [regex]  runs margincheck per case, 4 processes at a time
cd "$(dirname "$0")" || exit 1; rm -rf /tmp/mo; mkdir -p /tmp/mo; n=0
for f in $(ls /tmp/adv2 | grep resolved.json | sed 's/\.resolved.json//' | grep -E "${1:-.}"); do n=$((n+1)); (ONLY=$f node margincheck.mjs 2>&1 | grep -v deprec | grep -v "^MARGINS OK" > /tmp/mo/$f.txt) & if [ $((n%1)) -eq 0 ]; then wait; fi; done; wait
cat /tmp/mo/*.txt | head -12; echo "margin cases done: $n"; [ -n "$(cat /tmp/mo/*.txt)" ] && exit 1; exit 0
