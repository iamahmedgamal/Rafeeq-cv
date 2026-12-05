# Contact sheet re-cut at the shipping tip

What it is: the same render-digest sweep lane G ran at fa16b80 (266 renders, 14 cases x 19 looks), repeated at whatever engine tree actually ships, so the record and the shipped pages cannot drift apart. PDFs are not byte-stable, so every digest is taken through normalise-pdf.mjs.

What you need:
1. The engine bundle at the tip (a tree with `web/engine.mjs`, `web/template.typ`, and a matching `template.typ.sha256` lock).
2. The contracts tarball the tip was built against, unpacked so that `<case>.resolved.json` files exist in one directory.
3. The normaliser, `normalise-pdf.mjs`, from a tree that has it (default path `/downloads/eng67/engine-pdf/web/normalise-pdf.mjs`; override with `NORMALISE=`).

Run:

    node recut.mjs <engine-root> <case-dir> <out.json> 90

It resumes: run the same command again until it prints `complete 266 of 266`. A 4 second smoke run produces 44 digests, so the whole sweep is a few minutes.

**What is proven and what is not.** The harness has been smoke-tested only: 44 of 266 digests produced in 4 seconds against fa16b80, resuming correctly. It has never been run to a full 266-digest sweep, so the first full run at the tip is also its first full run at all. Treat the run as unproven until it prints `complete 266 of 266`, and check the digest count before comparing anything.

Then compare against the previous record, `../RECUT-fa16b80.json`:

    node -e "const a=require('../RECUT-fa16b80.json'),b=require('<out.json>');let same=0,diff=[],err=[];for(const c in b)for(const l in b[c]){if(String(b[c][l]).startsWith('ERROR'))err.push(c+':'+l);else if(a[c]&&a[c][l]===b[c][l])same++;else diff.push(c+':'+l)}console.log({same,changed:diff.length,errors:err.length});console.log(diff.join('\n'))"

Report: renders attempted, errors, how many digests are identical to the fa16b80 record, which cases changed, and the 19 per-look digest values. A changed digest on a case nobody marked as changed is the signal worth chasing; an identical count with a new template hash means the template changed nothing observable.

Notes: the harness writes its scratch PDF to `/tmp/recut-x.pdf`, so do not run two instances at once. Every case and look is independent, so a paused run is safe to resume.
