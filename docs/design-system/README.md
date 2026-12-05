# Lane G design records

These are the records the design lane (lane G) kept while the CV looks and the
style surface were being designed: measured numbers, template specs and
critiques, the contact-sheet re-cut harness, and the scripts that produced the
numbers. They are documentation. Nothing here is built, imported or run by the
app, and no source file or lock in this repo was touched by the commit that
added them.

## Where they came from, and why that matters

Lane G's sandbox was lost when the task expired. Its files were never committed
anywhere, and /downloads on that box is gone. These copies were rebuilt by
replaying the lane's own file writes, in order, out of its archived transcript:
the heredocs, write calls and in-place edits it ran against its own working
copy. Each rebuilt file was then checked against the byte sizes the lane itself
printed at 15:56 on 2026-12-05, in its final inventory of the directory.

Two independent checks passed:

- Every file here matches that inventory byte for byte, except the three build
  scripts the inventory did not list (render-look.mjs, render-syn.mjs,
  fs2audit3.py). Those were copied by the lane into build/ at 15:56 from
  working scripts and have no recorded size.
- Three files here (TEMPLATE-CRITIQUE-v3.md, TEMPLATE-PHOTO-CONTRACT.md,
  TEMPLATE-PICKER-KEYS.md) are byte identical to the copies already in docs/,
  which is what a faithful rebuild should produce.

## What is not here

Five records are missing on purpose, because a rebuild that is almost right is
worse than an absent file: the next lane would build on numbers nobody can
vouch for.

- DESIGN-SYSTEM.md (18,979 bytes at the inventory). The rebuild came out 65
  bytes long after removing one section that a retried command had inserted
  twice, and the remaining difference is unexplained.
- TEMPLATE-SPEC-v3.md (19,016 bytes). The rebuild came out 783 bytes short; one
  later amendment did not reproduce.
- FS2-AUDIT.md (7,958 bytes). Its base was computed from 38 rendered PDFs that
  no longer exist, not written as text, so it cannot be rebuilt from the
  transcript at all.
- TEMPLATE-RESEARCH-v3.md (3,894 bytes). Same reason: it was assembled from
  fetched research files kept in a temporary directory.
- build/tokens.mjs (15,411 bytes). The rebuild came out 8 bytes long.

The current TEMPLATE-SPEC-v3 in docs/ (TEMPLATE-SPEC-v3-b49496bb.md, 10,681
bytes) is an earlier revision and is not affected by this.

## The rule these files keep

A number in these records is only usable with the file and the revision it was
measured at. Every measurement file names its engine commit and contracts
version; MEASUREMENTS-INDEX.md maps each number to the file that holds it.
