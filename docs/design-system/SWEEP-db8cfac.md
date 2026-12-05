# Sweep at db8cfac (engine tree, contracts 1.0.62, template 3a92eb78120a)

Run serially, one gate at a time, defaults per template. Parallel runs are unsafe: the gates write
fixed paths under /tmp (/tmp/hc.pdf, /tmp/cc.pdf, ...), so two runs read each other's PDFs. An
earlier parallel attempt produced two crashes and one bogus "13 split headers" from overwritten
renders; that result is discarded and nothing in this file came from it.

Re-cut: 247 renders (19 looks x 13 corpus cases), 0 failures, 247 of 247 normalised digests
identical to the 1.0.62 pin. Nothing moved at db8cfac.

## clean-1, complete

| gate | result |
|---|---|
| cases.mjs preflight | CASES OK, 36 resolved cases |
| headcheck.mjs | HEADERS OK, 654 entries, 72 renders |
| groupcheck.mjs | ROLES OK, 9 renders |
| casecheck.mjs | OK, 36 renders |
| rawcheck.mjs | OK, 36 renders, 333 bullets |
| datecheck.mjs | OK, 36 renders, 263 date lines |
| pagecheck.mjs | OK, 46 renders, 30 multi-page |
| framecheck.mjs | OK, 108 renders |
| inkcheck.mjs | OK, 36 renders, sides/top >= 12 mm, bottom >= 8 mm |
| textcontrast.mjs | OK, 22 renders, every word >= 4.5:1 |
| photogate.mjs | OK, 2 pairs, no page added (tree fixture, no env set) |
| railcheck.mjs | RAIL SKIPPED, judges sidebar looks only |
| panelcheck.mjs | OK, 16 of 16, skipped no-panel looks |
| font-guard-test.mjs | OK, all four refusals |

Pass 12, skip 1, fail 0.

## classic-1, partial

Pass: groupcheck (9 renders), casecheck (36), rawcheck (36, 333 bullets), datecheck (36, 263 date
lines), pagecheck (46 renders, 32 multi-page).
Not run: headcheck, framecheck, inkcheck, textcontrast, photogate, railcheck, panelcheck,
font-guard-test.

## Stopped here by instruction

Main stopped this sweep after classic-1's pagecheck. The reason is sound: three lanes sweeping the
same box on a tree whose gates still share fixed /tmp paths cannot produce three trustworthy
totals, because a gate's verdict can depend on another run's render. The authoritative sweep runs
once, on the final tip, after the temp paths are per-process, and one lane runs it end to end. This
file is the partial record, not a green sweep: clean-1 is complete, classic-1 is five gates in,
compact-1 and margin-all were never started.

## compact-1, not started

## margin-all.sh, not started

## Next run

Continue serially from classic-1 pagecheck, then compact-1, then margin-all. Give each gate 90-100 s
on this box: framecheck and pagecheck take longer than 30 s here. Record pass, skip and fail
separately; a look with many skips is not a green look.
