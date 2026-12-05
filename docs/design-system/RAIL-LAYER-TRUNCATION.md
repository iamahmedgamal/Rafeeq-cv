# Rail contact text layer: measured truncation, both directions

Run 14:03, tree /downloads/eng-fa16 (fa16b80) plus my clip prototype mockF. Synthetic cases built by cloning 02-en-experienced (LTR) and 01-ar-experienced (RTL) and replacing the LinkedIn contact with a URL of the exact length asked for. sidebar-1, fit none.

Method: pdftotext -layout, strip whitespace and bidi marks, then (a) is the whole URL present contiguously, (b) if not, the longest contiguous substring of it that survives.

| variant | case | input | longest contiguous substring in layer | whole |
| --- | --- | --- | --- | --- |
| ships now (widest-prefix break, no clip) | LTR | 141 | 61 | no |
| ships now | RTL | 46 | 34 | no |
| ships now | RTL | 100 | 30 | no |
| clip prototype | LTR | 141 | 115 | no |
| clip prototype | RTL | 46 | 46 | yes |
| clip prototype | RTL | 100 | 41 | no |

Two findings that matter more than the table.

1. The clip is not the cause of the LTR loss, it is the mitigation. With the clip, 115 characters survive contiguously at a 141-character input; without it, the widest-prefix break scatters the string across three lines and only 61 characters survive as a contiguous run. So the clip already helps the layer in LTR, and lane H's 121/122 reading is the same effect measured on a different synthetic case.

2. The RTL loss is a different mechanism, and it is the severe one: the run is emitted from the right edge inside the clip, so extraction keeps roughly what fits and drops the rest. My 46-character RTL case survives whole, but the 100-character one keeps 41, so the cap is real and sits where lane H put it.

## Why I did not ship a fix in this run

The three candidate fixes and what each costs:

1. Mask the tail with a paper-filled rectangle instead of clipping, so the whole run is emitted unclipped and stays extractable. Rejected after working the geometry: unclipped text overflows past the 50 mm rail into the main column, and the mask needed to hide it would be painted over the main column, because the rail paints last. A mask confined to the rail width cannot cover overflow that leaves the rail.
2. Draw the visible prefix as text and the full string invisibly underneath. This works in both directions and is what I built first, but the layer then carries the truncated form and the full form, which is the duplication Main rejected.
3. Clip the paint but keep the glyphs extractable, i.e. set the tail's text rendering mode to invisible (Tr 3) rather than clipping it away. This is the only option that gives one visible line, one complete contiguous URL, in both directions, with no duplicate. It cannot be done from the template: the clip is a path in the content stream and changing it means a PDF-level pass, which is the engine post-processor's area (the same machinery that was tried for the harakat marks).

So the fix belongs in the engine's PDF pass, not in template.typ, and it needs the architect. My recommendation is option 3, with option 2 as the fallback if the pass proves unreliable, and the duplication stated openly if it is used.

No template was changed, nothing re-pinned.

## Tried and failed in this run, so nobody repeats it

- `text(dir: ltr)` on the contact run: renders, no change to the layer in RTL (41 of 100 survives either way). The clip cuts the run regardless of declared direction.
- `box(dir: ltr)` around the run: does not compile on this Typst version, the render fails outright. Worth knowing before it costs someone twenty minutes.
- Masking the tail with a filled rectangle: rejected on geometry, see option 1 above.

The mechanism is in how the run is emitted inside the clip, not in the direction attribute, so no template-level attribute is going to fix it. That is why the recommendation is a PDF-level pass.

## a17debe0, the app tip template (tested 2026-12-05 14:07, decision: does not ship)

File: app/src/main/assets/pdf/template.typ inside cv-android-tip-b93c10f659ce, sha256 a17debe019c71950a8e75b312154d45c4ac013e712e4379a6466b2c7f9247993, 35,527 bytes. It adds `rail-clip` (one-line clip at a 7 pt gutter, drawn dots, direction-aware cut) and `rail-keep-whole`, which writes the whole value again one row below in a transparent fill scaled to end inside the MediaBox.

Rendered with the same four synthetic cases in a local tree (/downloads/engA17run, lock reblessed there only). Copy order read with PyMuPDF text and pdftotext -raw, which agree.

| case | contact chars | copies of the URL in copy order | contiguous in copy order | URI annotation |
| --- | --- | --- | --- | --- |
| LTR 141 | 141 | 2 | 141 of 141 | one, 149 chars |
| LTR 293 | 293 | 2 | 293 of 293 | one, 301 chars |
| RTL 46 | 46 | 1 (fits, no clip) | 46 of 46 | one, 54 chars |
| RTL 100 | 100 | 2 | 100 of 100 | one, 108 chars |

The exact contact text in copy order for LTR 141: the clipped prefix "linkedin.com/in/" plus 16 characters, immediately followed with no separator by "linkedin.com/in/" plus the full run. Pasted into a browser that is one invalid token. The template's own comment states the trade.

Also measured: the shipped engine at 3a92eb78 keeps the whole contact once in copy order (141 of 141, 293 of 293, 46 of 46, 100 of 100) and carries a complete URI per fragment, so its defect is layout only (the URL wraps over five rail lines), not lost characters. The earlier numbers in this file came from pdftotext -layout, which reads column by column and interleaves the rail with the main column; in copy order the shipped engine loses nothing.

Diff against 3a92eb78: two hunks, 82 changed lines, both in the rail contact area (a new `rcontact` size token, and the contact block rewritten). Nothing else moved.
