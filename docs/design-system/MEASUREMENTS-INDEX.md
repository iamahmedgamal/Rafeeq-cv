# Lane G measurement records

Every number this lane quotes, with the file that holds it. All at engine fa16b80 with contracts 1.0.63 unless a file says otherwise; the project has since moved past that base, so a final re-cut at the shipping tip is still owed.

| What | Result | File |
| --- | --- | --- |
| Render digests, 14 cases x 19 looks | 266 renders, 0 errors; 247 shared with the 1.0.62 pin, 152 identical, 95 changed and all 95 on the five marked cases x 19 looks | RECUT-fa16b80.json |
| Margins, 14 cases x 3 default looks | 252 renders, 0 violations; body bottom 12.1 mm, footer 8.9 mm, top ink 12.7 mm | MARGIN-fa16b80.md |
| Margins, the 16 remaining looks on the two tightest cases | 192 renders, 0 violations; with the default three that is all 19 looks, 228 renders | MARGIN-fa16b80.md |
| Text paint, all 19 looks | 418 renders, 0 violations, every word >= 4.5:1 | TEXTPAINT-fa16b80.md |
| Worst ratio per look | bullet 5.33:1 everywhere; worst word 7.11; body and dates 8.86 | CONTRAST-7TO1-fa16b80.md |
| Name first line | all 19 looks on 02-en-experienced; layout extraction correct in Arabic, `-raw` reverses as documented | this file, run 13:44 |
| Rail bottoms, sidebar-1 on 13-en-rail-fill | 81.3 mm at 8.5 pt, 66.9 at 7.5, 54.6 at 6.5, 63.6 with clipping and dots | TEMPLATE-SPEC-v3.md section 13 |
| institutional-1 | designed and rendered in the prototype, absent from the engine | institutional-1-implementation.md, spec section 14 |
| fontScale 2.0 overflow audit, 19 looks x 2 directions | 38 renders: no visible glyph lost (7 Arabic renders each drop one U+2066 isolate), 0 real collisions (2 flagged pairs are isolate-mark bbox artifacts, checked at glyph level); tightest ink 12.1 mm sides, 8.9 mm bottom, top 11.85 mm on framed-1 (its own frame stroke, same at 1.0) | FS2-AUDIT.md |
| a17debe0 (app tip template) | copy pastes the URL twice with no separator, whole in copy order, complete URI kept; does not ship, the engine's wrap stays | RAIL-LAYER-TRUNCATION.md |
| Copy order vs layout order | the shipped engine keeps the whole contact once in copy order at 141/293 LTR and 46/100 RTL; the earlier 61/57/34/30 came from pdftotext -layout | RAIL-LAYER-TRUNCATION.md |
| Rail column at 2x (rbody 17 pt), sidebar looks | no overflow, no clip, no collision; the rail budget test fails and contacts move into the header, the designed fallback | FS2-AUDIT.md, last section |
| Style surface (Design mode) | ruling 15:10: page card on screen, controls in sheets, style values as a document copy, every control at 2.0 in both directions; 8 acceptance checks | STYLE-SURFACE-SPEC.md |
