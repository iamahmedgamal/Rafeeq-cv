
### panelcheck, second change of shape (twotone-1 miss, found by an independent ink measurement)

The first rewrite made the gate find the fill first, but its row test counted differing pixels every other pixel
and needed 6 hits per row. An Arabic descender is only a few pixels wide at 200 dpi, so the last line's tail was
skipped and the gate measured the row above it: it read 1.8 mm on twotone-1 level 3 long summary where QA's
independent ink instrument read 1.1 mm. The row test now scans every pixel, needs 2 hits, and uses a summed
channel distance. The pass line is 1.7 mm *measured*, which is the 1.5 mm contract floor plus 0.2 mm for the
gate's own optimism (it reads the last pure-fill row and the last pure-ink row), and the OK line prints the count
and the worst case instead of the bar: "64 of 64 renders clear 1.7 mm measured; worst 2 mm at ...". A gate that
prints only its own threshold cannot be checked by anyone else.

### harakat: dropped in the render projection, and why the text layer was not repaired instead

Combining marks (U+064B-U+065F, U+0670) are dropped before typesetting (`project.mjs`, applied on every compile path
in `engine.mjs`). This is the fact, not a temporary state: the text layer for this compiler's output cannot be
reassembled. It draws a base+mark cluster as a zero-width mark glyph plus the base glyph, and each of them carries the
cluster's text, so every extractor returns the word broken and duplicated ("حسا ًبًبا" for "حسابًا" in pdftotext,
"حساًبًًبا" in mutool).

Six repairs were measured on the delivered PDF before the projection was chosen, and each one is wrong:

| repair | result |
| --- | --- |
| mark glyph mapped to the mark alone | `حسا ببا`, base duplicated and one letter lost |
| mark glyph mapped to the base alone | unchanged garbling |
| mark glyph's ToUnicode entry deleted | `جيد د`, a letter lost |
| /ActualText rewritten to the base | `حسا ببا` |
| /ActualText removed | `حسا ًبا`, the word splits at the mark |
| mark glyph wrapped as an /Artifact | marks still extracted, order still wrong |

The rendering was byte-identical in every variant, so the page was never the problem. A page whose text cannot be
searched or copied is worse for a CV than a page whose text is right with the marks not drawn.

What stays true: the model keeps every mark, so the editor, the exports and JSON Resume are whole; the export screen
says the PDF prints without harakat (`ui.export.marks`); and `markgate.mjs` holds the delivered text layer to no marks
and every marked word whole, with `MARK_PROJECTION=0` as the proof that it can fail (44 failures on 14 marked cases).
