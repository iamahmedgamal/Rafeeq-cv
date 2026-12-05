# Style surface: the page stays on screen

Design ruling from Main, 2026-12-05 15:10, from the competitor study, for the style surface only:

> Keep the page on screen while styling. An A4-ratio page card that can be pinched to zoom, with the style controls in sheets over it, not on separate screens. Text editing can stay its own screen; there is no side by side on a phone and I do not want one.

Two constraints that come with it: style values live with the document as a copy, so a template change never rewrites a saved CV; and every style control has to work at font scale 2.0 in Arabic and English.

This file turns the ruling into numbers lane B can build against. All tokens named here come from contracts/tokens.json and DESIGN-SYSTEM.md; nothing new is invented except the surface layout numbers in section 2, which are marked as this file's own.

## 1. Where it sits

The app already has a Write / Design / Check segmented control (DESIGN-SYSTEM.md, components). The style surface is Design mode, and it replaces every separate style screen. Write mode keeps its own screen. There is no side by side and no second pane at any width; a wide screen gets a wider card, not a second column.

Structure: one page card, one bottom sheet, one toolbar row. The card never unmounts while the user is in Design mode.

## 2. Page card

- Ratio is the document page: A4 210 x 297 mm (tokens page.A4), or Letter when the document says so. The card's aspect ratio is the page's, so the card is not a fixed image shape.
- Fit: the card's width is the content width minus s4 (16 dp) on each side. At 390 dp wide that is 358 dp, so the card is 358 x 506.3 dp. Height never drives the layout; the card scrolls in a vertical scroller whose top inset is s4.
- Chrome: radius 6 (radius sm), elevation e2, 1 dp rule border in the outline token, 2 dp of page shadow. No chrome over the page itself: no corner labels, no watermark, no "preview" ribbon.
- Content: the page as the export will render it, at device pixel ratio, drawn from the same engine call the export uses. The preview never re-flows text with its own layout, because a preview that lays out differently is a promise the PDF does not keep.
- Page count: a caption under the card, "Page 1 of 3" (the existing footer string family), updating as the document grows. At font scale 2.0 most documents become two pages and Arabic sidebar looks become three; the caption is how the user learns that without opening the export.
- Empty state: the card shows the page with whatever content exists, never a placeholder graphic. A CV with one section is a real page with white space, and that is honest.

## 3. Zoom

- Range 1.0 to 3.0, where 1.0 is fit-width as in section 2. Pinch is continuous, anchored at the focal point, no snap during the gesture.
- Double-tap toggles fit-width and 2.0, animated at base 200 ms decelerate. Under reduce-motion the toggle is instant.
- Pan: one finger pans only while zoomed above 1.0; at 1.0 a vertical drag scrolls the page list, not the card. Pan is clamped to the page bounds, with 0 overscroll, so the card can never be dragged off screen.
- No reflow, no re-render and no re-fetch during a gesture: the zoom is a transform on the already-rendered page bitmap, and a crisper tile is requested when the gesture settles.
- The toolbar and sheet stay put while the card zooms. Zoom is a property of the view, not of the document, and it is never saved into the style copy.

## 4. Sheet

- Bottom sheet, radius 20 on the top corners, scrim 32% of the ink token over the card, drag handle 32 x 4 dp, radius pill, centred, s2 above the sheet's top edge.
- Detents: peek at 40% of the screen height (the control list scrolls inside it), half at 60%, full at 90%. Peek must always leave at least 30% of the card visible above the sheet, so the user can see the change land while dragging a control.
- Motion: sheet opens at base 200 ms decelerate, closes at fast 120 ms accelerate; reduce-motion collapses both.
- The sheet holds every style control in one scroll, grouped as Template, then Style. No nested sheets, no second-level picker screen: the 19 templates are a grid inside the same sheet.
- Each control commits live. There is no Apply button and no Done button. A change is visible on the card before the finger leaves the control, which is the whole point of keeping the page on screen.
- Undo: every commit is one undo step in the document's existing history. A template change is one step, not one per internal field.

## 5. Controls, and what each one does at font scale 2.0

The style values are the contract's own: templateId plus style.margins, style.dateFormat, style.digits, style.photoShape, style.fontSizeScale, style.accent, and the header photo. Labels are the shipped strings in i18n/ui.en.json and ui.ar.json (ui.editor.style, ui.editor.template, ui.editor.accent, ui.editor.digits, ui.editor.fontScale, ui.editor.margins, ui.template.name.*).

| control | form | at 1.0 | at 2.0 (Arabic and English) |
| --- | --- | --- | --- |
| Template | grid of 18 cards (institutional-1 omitted, see section 7), 2 up at 1.0, each a live thumbnail of this document in that look | 2 columns, name caption under each | 1 column, name wraps to two lines, thumbnail keeps the page ratio; the grid scrolls, nothing is truncated with an ellipsis |
| Accent | 6 fixed swatches, 48 dp target, 28 dp dot, 1.5 dp ring when selected | one row of 6 | one row of 6, swatches stay 48 dp because they are touch targets, not text; the row scrolls horizontally if the width cannot hold 6 x 48 + gaps |
| Margins | segmented control, 3 segments, 48 dp | one row, labels Compact / Normal / Relaxed | segmented control becomes three stacked 48 dp rows with the label above, because a 3-up segmented control at 2.0 cannot hold "Relaxed" in Arabic without clipping |
| Font size | slider 1.0 to 2.0 with a value label | slider row, value chip at the end | slider row becomes two rows: slider, then value chip; the chip reads the same number, never a rounded word |
| Digits | segmented, 3 options | one row | three stacked rows, each with its own sample (١٢٣ / ۱۲۳ / 123) so the choice is legible without reading the label |
| Date format | dropdown | one row | one row, sheet menu opens full width, each option one line |
| Photo shape | segmented, round and square | one row | two stacked rows |

Rules that apply to all of them:

1. Every label is allowed to wrap to two lines and is never ellipsised. A control that cannot say what it does at 2.0 is broken, not compact.
2. Minimum target 48 x 48 dp at every scale (DESIGN-SYSTEM.md). Text grows; targets do not shrink.
3. The sheet scrolls. At 2.0 the control list is roughly twice as tall, and the peek detent shows fewer controls, which is correct: the card keeps its share of the screen.
4. Direction: in Arabic the sheet, the card and the toolbar mirror. The page inside the card does not: it keeps its own document direction, so an Arabic document is RTL on the page and an English document is LTR, whatever the UI language is.
5. A control whose change the engine cannot render is not offered, and that means absent, not disabled and not badged. See the institutional-1 note in section 7.

## 6. Style values live with the document, as a copy

Ruling from Main, 2026-12-05 15:12: copying only the template's name into the document is the failure we are avoiding. If a document names its template and nothing else, then the day that template is fixed or retuned, every CV already saved, and already sent to an employer, changes under its owner. So the document keeps the values it rendered with.

- Applying a template **resolves the template's style at that moment and writes the concrete values into the document**: margins, dateFormat, digits, photoShape, fontSizeScale and accent, each as an explicit value in the document's own style block. The block never holds a reference that the renderer resolves later.
- `templateId` stays alongside those values as provenance only: it is what the UI shows as "based on Clean", and it is what a future "reset to this template's own values" would read. **The renderer reads the document's style block and never reaches for the template's current definition.** A change to the template file cannot move a saved document.
- If the user has already overridden a value, applying a template does not silently take it back: the sheet shows the template's value as the new base and keeps the user's explicit overrides as explicit values. Either way, what is written is a concrete value, never a default to be filled in later.
- Changing one style control writes only that field, in that document. There is no global style, no bulk restyle, no server-side style profile, and no "apply style" step that touches other documents.
- Unknown keys in the style block are preserved untouched on save, so a document written by a newer app opens and re-saves in an older one without losing anything. Same rule the resolved-case contract already follows.
- Export reads the document's block, which is the block the card is showing. A document saved at fontSizeScale 1.4 exports at 1.4.
- Undo: applying a template is one undo step that restores the whole previous style block.

### 6a. The snapshot covers the layout parameters too

Ruling from Main, 2026-12-05 15:12, replacing the three options this section used to carry: the snapshot is extended, not versioned. The render input is a set of values, so the document records all of them at the moment a template is applied:

- the six style fields (section 6);
- **the four computed page margins in millimetres, and the fit level they were computed at.** Not the margins field, and not a tokens lookup: the template derives them per look. Read from template.typ at 3a92eb78, `off` is compact -3, normal 0, relaxed +4; `mx0 = max(12, look.margin + off)`; `mxb = min(mx0, 12mm)` at level 2 and above; then a per-look floor, cards-1 15 mm, band-1 and bandcolour-1 and creative-1 and twotone-1 14.5 mm, boldheaders-1 and marker-1 and magazine-1 12.3 mm. `my` is 12 mm at level 2 and above, else `max(12mm, mx0 - 4mm)`. The four sides are `mstart` (plus rail width 58 mm and rail gap 8 mm for the sidebar looks, start side only), `mx` at the end, `mtop = my + 1.0mm` (0.3 mm at level 3), and `mbot = my + 1.2mm`, or 5.2 mm when the page footer is on. So clean-1 at normal margins is 15 mm, not 16: the tokens table is an input, never the answer;
- **the derived band numbers, not a geometry block.** Which of band-1, bandcolour-1 and creative-1 is in play, the fill colour it resolves to (accent for bandcolour-1, #EDEDED for creative-1, #F2F2F2 otherwise), the band's horizontal padding and outset, its top and bottom inset, and the half section gap before its first section;
- **the 11-parameter size table row as resolved at that level**, not as written in the table: at level 3 the template takes `min(secgap, 12pt)` and `min(entrygap, 7pt)`, and `body` is `min(10pt, body)` at level 3 or `body * fontSizeScale` otherwise;
- rail width 58 mm, rail gap 8 mm, rail padding 4 mm, the rail text width those produce, and the rail's own size constant;
- the accent resolved to a literal colour;
- the inputs that select between those branches, because they cannot be recovered from the outputs: the fit level, the footer flag, the direction, and fontSizeScale.

The rule for this whole section, in one line: **if a value is derived, the derived value is stored.** A document that cannot reproduce its own render is not a snapshot. It also means the document stores both the derived margin sides and the level they were derived at, so a later change to the derivation is visible as a difference rather than as a silent shift.

The renderer takes every parameter from the document when the document has it, and falls back to the template only for a document written before this existed. `templateHash` is recorded as provenance and for diagnosing a document that renders differently from a fresh one, but it never gates a render and the user is never asked a question about it.

That is option two's correctness without its packaging cost, because there is nothing to version: the document carries what it needs.

Field names and the exact shape are the architect's to fix in the contract; this file proposes one additive block, the resolved values plus templateId and templateHash, and asks for nothing else. It is additive, so an older app that does not know the block keeps it on save (section 6, unknown keys).

### 6b. What the snapshot does not cover

A change to the rendering algorithm itself, rather than to its parameters, can still move an old document: how a line is broken, how a run is shaped, how a page is measured. We accept that. When it becomes real, the answer is to bump the document's render version and migrate those documents, not to freeze the engine. The document's render version is the field that makes that migration possible, and it is the one thing in this section that must exist before the first algorithm change, not after it.

## 7. What the 2.0 constraint actually costs, measured

The audit behind this section is FS2-AUDIT.md, same folder: 19 looks, Arabic and English, at doubled sizes, with a control that proves the test can fail.

- No look overflows its frame, clips a visible glyph or collides at 2.0. Across 38 renders, the character multiset matches at both scales except for one U+2066 isolate mark in each of seven Arabic renders, and the two word-level overlaps flagged are bidi-box artifacts, checked at glyph level.
- Ink stays inside the margins: 12.1 mm on the sides, 8.9 mm at the bottom, and the 11.85 mm top on framed-1 is that look's own frame stroke, identical at 1.0.
- The page grows: every look becomes two pages at 2.0, and most Arabic looks three. The card's page caption is what tells the user, and the export matches it.
- The rail column has its own size constant, so a build that scales only the main sizes leaves the rail at 1.0. When the rail is scaled too, sidebar-1 and sidebarcolour-1 drop the rail and move the contacts into the header: the engine's own budget check fires and falls back. The card must show that, not hide it.
- institutional-1 is omitted from the template grid entirely, by Main's ruling of 15:11: not disabled, not badged, gone until the engine renders it. It has a name in the picker strings (ui.template.name.institutional-1) and no implementation in the engine, and the renderer fails on it (spec section 14, with the architect). The string stays where it is for the day the look lands; the grid shows 18 cards, not 19.

## 8. Acceptance checks for lane B

1. In Design mode the card is on screen in every state: default, sheet peek, sheet half, sheet full, zoomed, and while a control is being dragged. No transition blanks the card.
2. Card aspect ratio equals the document page ratio at every width, measured from a screenshot, not from the layout tree.
3. Pinch from 1.0 to 3.0 and back, focal anchor holds within 2 dp, no reflow, no re-render flash.
4. Changing template on a document with non-default margins, accent and digits leaves those three values unchanged in the saved file. Read the saved JSON, do not trust the UI.
5. Unknown style key written by hand into a document survives an open, a template change and a save.
6. Every control in section 5 at font scale 2.0, in Arabic and English, with no ellipsis, no clipped label and no target under 48 dp.
7. The page caption matches the exported page count for a document that spills to two and to three pages.
8. The template grid shows 18 cards. institutional-1 is absent, not disabled and not badged, and no code path can reach it from the grid.
9. The snapshot holds for style: change a template's default style values in the template file (its accent, its margins field), reopen a document saved before the change, and the document must not move. Compare the rendered page before and after, digest or ink, not the style block alone. The derived-margin case is check 13.
10. The renderer never reads the template for style: with the template's style defaults replaced by deliberately wrong values (accent pure red, margins relaxed), a saved document still renders its own values.
11. Applying a template writes concrete values, not references: read the saved JSON and confirm the six style fields and the layout block (resolved size table row, rail numbers, band numbers, the four computed margin sides and the fit level) are present with literal values, and that the only provenance fields are templateId and templateHash.
12. The parameters win over the template: retune the look's rail width and its size table in the engine template, reopen a document saved before the retune, and the page must not move. Compare the rendered page, digest or ink, not the block. Then open a document written before the snapshot existed and confirm it still renders from the template, so the fallback path is exercised too.
13. The derived values are the stored ones: render a document, change the look's own margin value in the engine template, reopen the document, and the page must not move, with the fit level in the document unchanged. The same test for the band numbers on band-1 and bandcolour-1, and for the resolved body size at fontSizeScale 1.4, where the stored body must be the scaled one and not the table's.
