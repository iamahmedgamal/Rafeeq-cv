# institutional-1: design done, engine implementation missing

State at 13:32, checked on the fa16b80 tree.

- The design exists and renders: /downloads/cvwork/design/templates/proto-v3/out/institutional.{en,ar}.{plain,photo}.{png,pdf,html}, built 04 Dec 22:00, both scripts, with and without the photo slot.
- The engine does not have the look. `grep -c institutional template.typ` returns 0 on /downloads/eng-fa16/engine-pdf/web, and the P map carries 19 looks.
- Rendering the engine with `templateId: "institutional-1"` fails with `cannot access fields on type none`. That error is not a layout defect: `P.at(data.templateId, default: none)` returns `none` for an unknown name and the next field read dies. An unknown templateId should fail with a named error instead; worth a guard in engine.mjs separately from this look.

## What the design is

A Europass-like centred masthead with rules: name centred, role and city under it, contacts on one centred line, a 1.2 pt ink rule closing the header, then sections whose labels are small caps on a light band.

Measured in the prototype (build.mjs, metrics for `institutional`): margin 18 mm, body 10 pt, line height 1.5, name 20 pt, role 10 pt, contacts 9 pt, section labels 9 pt, entry gap 10 pt, section gap 11 pt, bullet gap 2.4 pt, photo slot header-center, square, 24 mm.

Header CSS: `text-align:center`, `border-bottom:1.2pt solid #141414`, `padding-bottom:5pt`, `margin-bottom:5mm`. Section CSS: `font-variant-caps:small-caps`, `letter-spacing:0.09em`, `background:#F2F2F2`, `padding:2.5pt 4pt`. Arabic drops letter-spacing and small caps, which the prototype enforces with a rule that stays last in the sheet.

## What the engine needs

1. A P map entry `"institutional-1"` with the metrics above in the map's shape: name as a pair, role as a pair, contact a scalar, sec a pair, track 0.09em, body 10 pt, lead from line height 1.5, secgap 11 pt, entrygap 10 pt, bulletgap 2.4 pt, margin 18.
2. A header variant: centred block, name then role and city then one contact line, closed by a 1.2 pt ink rule, with the photo as a 24 mm square at header-center when a photo is present. The header must not wrap the contacts into the rule.
3. A section-heading variant: small caps and tracking for Latin, banded background, no tracking or small caps under `ar`. The band is a background fill, not a rule, so it must not paint over the margin.
4. Nothing else changes: one text column, dates as text, no accent outside the name and rules.

## Verification before it joins the look set

- 14 corpus cases at this look: 0 errors, and the name is the first line of `pdftotext -raw` in every one.
- ATS invariants from spec section 6 hold: one column, dates as text, bidi counts within the recorded band.
- Margin measurement per case, on the same chunked harness the other looks use.
- Page split recorded per case (which cases run to two pages).
- Digests cut only after the above, so the look arrives with its own baseline rather than inheriting one.
