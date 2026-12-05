# CV templates v2 — redesign proposal (lane G)

Ahmed rejected the current PDF look. This is not a tweak: it replaces the look of all three
templates, keeps three templates, keeps the ids `clean-1`, `classic-1`, `compact-1`, and needs no
contract change. Nothing here is invented; every choice below carries the source it came from.

Buildable artifacts in this folder's sibling `templates/proto-v2/`:

- `build.mjs` — the generator (data + CSS, values in pt/mm). `node templates/proto-v2/build.mjs`.
- `out/{clean,classic,compact}-v2.{ar,en}.html` — six standalone documents.
- `out/*.pdf` — rendered A4, 1 page each, fonts embedded, 0 Type 3, no fallback font.
- Contact sheets: `G-v2-{clean,classic,compact}.png` (Arabic left, English right).

## What was wrong with the current look

The shipped templates put the name in the accent colour, put every section title in the accent
colour, and gave `compact-1` tinted heading bands. The result reads as a decorated web page rather
than a document. Every source below agrees on the opposite: a near-black name, one accent used
once, neutral rules, and hierarchy carried by size and weight.

## Sources, counted: 16

| # | Source | URL | What it gave |
|---|---|---|---|
| 1 | Harvard FAS, Mignone Center, "Guide to Creating a Strong Resume" | https://careerservices.fas.harvard.edu/resources/create-a-strong-resume/ | Section set and order (Education, Experience, Leadership, Skills), reverse-chronological entries, "formatting must survive conversion to PDF" |
| 2 | Jobscan, "ATS resume formatting mistakes" | https://www.jobscan.co/blog/ats-formatting-mistakes/ | Single column, no headers/footers/text boxes, no icons for contact details, standard section headings, recommended font list |
| 3 | Jobscan, "Best resume formats" | https://www.jobscan.co/resume-formats | Chronological is the floor: safest parse, preferred by recruiters |
| 4 | Awesome-CV, README | https://github.com/posquit0/Awesome-CV | Source Sans 3 for body, Roboto for headings, static faces only |
| 5 | Awesome-CV, `awesome-cv.cls` | https://github.com/posquit0/Awesome-CV/blob/master/awesome-cv.cls | Name 32 pt split light/bold, role 7.6 pt small caps in accent, contact 8 pt, grays #333333 / #5D5D5D / #999999, accent palette |
| 6 | Europass, "Create your Europass CV" | https://europass.europa.eu/en/create-europass-cv | Standard sections, 31 languages, tailor per application |
| 7 | Europass, CV instructions (EEAS PDF) | https://www.eeas.europa.eu/sites/default/files/europass_cv_instructions.pdf | "Retain the suggested font and layout", two pages is enough, do not change the wording of labels |
| 8 | LatexNotes, Jake's Resume guide | https://latexnotes.tech/blog/latex-cv-jakes-resume | US Letter 11 pt, narrow margins, small-caps section titles with a rule under them, entry as title-bold-left / dates-right, single column of plain text is what makes it readable |
| 9 | Novoresume, templates | https://novoresume.com/resume-templates | Real text layer, standard headings, tested against Workday/Greenhouse/Lever/Taleo/iCIMS; "Basic" is the popular one |
| 10 | Overleaf CV gallery (staff picks) | https://www.overleaf.com/gallery/tagged/cv | The popular set is built on typographic hierarchy, not decoration (Simple Hipster, AltaCV, CurVe) |
| 11 | Taqdeem, Arabic templates | https://taqdeem.net/en/templates | 43 RTL-first templates; "quiet single-column designs every screening system can read — the safest choice anywhere" |
| 12 | Tailor My CV, Arabic RTL templates | https://tailormycv.app/templates/arabic | Native Arabic section labels, ATS-tested claim, RTL is designed not flipped |
| 13 | Tailor My CV, bilingual CV guide | https://tailormycv.app/blog/arabic-english-bilingual-cv-guide | Numbers, dates and phone numbers stay LTR inside RTL text (bidi); standard Arabic headings beat creative ones; ATS struggles with multi-column bilingual layouts |
| 14 | LearnType, Arabic font readability test | https://learntype.app/blog/arabic-font-readability-size-line-height-weight-and-diacritics-tested | Print floor 10–11 pt for naskh body; line-height 1.5–1.8 with diacritics, 1.4–1.5 without; regular/medium beats bold at small sizes |
| 15 | Google Design, "Modernizing Arabic typography" | https://design.google/library/modernizing-arabic-typography-type-design | Cairo is legible at light weights and small sizes as body text; emulating calligraphy in type backfires |
| 16 | ResumeGenius, "20 best free Canva resume templates" | https://resumegenius.com/resume-templates/canva-resume-templates | The most-used Canva set is overwhelmingly "black and white, simple, minimalist", one accent colour, modern fonts |

Canva's own template pages and Novoresume's individual previews are JavaScript-only and could not be
read as text; the two entries above are the readable accounts of the same catalogue and are marked as
such in the table.

## The spine all three share (and why)

| Rule | Value | Taken from |
|---|---|---|
| One column, no tables, no text boxes, no graphics | always | 2, 3, 8, 11, 13 |
| Contact details in the body, as text, no icons | always | 2 |
| Name in near-black, not in the accent | `#141414` | 5 (name uses text colour, accent only for the role), 16 |
| One accent colour, used once per document | `#0F766E` (the product accent) | 5, 16 |
| Section titles: small caps, letterspaced, ink, thin rule under | 9.5–10 pt Latin, tracking ≤ 0.09 em | 8, 5 |
| Section titles in Arabic: no caps, no letter-spacing, medium weight | 10.5–11.5 pt | 14, 15, 12 |
| Entry line: title bold at the start, dates right-aligned, muted | body size, dates −1 pt | 8, 5 |
| Second entry line: employer · place, muted | body − 0.5 pt | 8 |
| Bullets: hanging indent, drawn dot, 2–2.8 pt between items | body size | 8, 2 |
| Body: 10–10.5 pt Latin at 1.3–1.36 leading; Arabic at 1.5–1.6 | per template | 14 (print floor 10–11 pt; 1.4–1.5 without diacritics) |
| Page: A4, side margins 14–18 mm, one page | per template | 8 (narrow margins), 7 (brevity) |
| Dates, phone, email, URLs isolated as LTR runs inside Arabic | always | 13 |
| Title tracking capped at 0.09 em | always | architect's port measurement: above 0.09 em poppler splits title letters in the text layer |

| Standard section labels only | from the contract's `doc.*` keys | 2, 7, 12, 13 |

## The three looks

All numbers are pt unless marked mm. Arabic values differ only where the script requires it.

### clean-1 — "Rule" (the default)
- Header: name 24 (ar 23) bold ink; role 10 (ar 11) accent; contact 8.5 muted, middot separators.
- Section titles: 9.5 (ar 11) small caps, 0.085 em tracking, ink, 0.6 pt `#D6D6D6` rule full width. Small caps, not upper case: the text layer keeps the typed case (architect's ruling).
- Entries: title bold / dates right; employer · place at body size in `#333333`; bullets 10.5 at 1.34 (ar 1.55) with a real `•` glyph.
- Spacing: section gap 12, entry gap 10.5 (1em floor), bullet gap 2.6, margins 15 mm.
- Taken from: 8 (rule under small-caps titles, two-line entries), 2 (single column, standard labels), 16 (neutral base, one accent).

### classic-1 — "Centred"
- Header: centred masthead, name 26 (ar 24) bold, role 10 (ar 11) accent, contact 8.5 centred, one 1 pt accent rule under the masthead only.
- Section titles: centred, 10 (ar 11.5), small caps 0.09 em tracking, with a short 0.8 pt ink underline as wide as the title.
- Entries: same two-line structure, left/right edges kept flush, body 10.5 at 1.36 (ar 1.6).
- Spacing: section gap 13, entry gap 10.5 (1em floor), margins 18 mm.
- Taken from: 1 and 6 (the institutional, centred resume that universities and Europass still ship), 5 (accent used exactly once, in the masthead), 16.

### compact-1 — "Dense"
- Header: name 20, role 8.5 (ar 9.5) accent, contact 8, all in one tight block.
- Section titles: 9 (ar 10.5) small caps 0.078 em tracking, ink, 1.1 pt accent underline full width. The role line is ink here, so the accent is used once, on structure.
- Entries: body 10 at 1.3 (ar 1.5), entry gap 10 (1em floor), bullet gap 2, margins 14 mm. Measured on the sample: the same CV ends at 58% of the page height in compact-1 against 66% in clean-1 (English), so roughly 12% more content fits on a page.
- Taken from: 5 (Awesome-CV's dense, rule-led layout), 7 (Europass keeps its layout tight and brief), 3 (chronological, packed but parseable).

## Arabic specifics, and the numbers behind them
- No `text-transform`, no `letter-spacing`: Arabic does not letterspace and small caps do not exist (12, 13).
- Body at 10–10.5 pt with 1.5–1.6 leading: the print floor for naskh is 10–11 pt, and 1.4–1.5 without diacritics (14).
- Headings at medium/semi-bold, not bold: heavy Arabic cuts lose the thin connectors at small sizes (14, 15).
- Latin runs inside Arabic are isolated (`bdi dir="ltr"`), so `C++` stays `C++` and `test.user@example.com` keeps its dots (13). The prototype does this and it is visible in the rendered sheets.
- Dates sit at the inline-end edge, which is the left in Arabic, and read start→end as a single unit (13).

## What this asks of the architect
- No new tokens, no new fonts: the bundle already carries Noto Sans (Latin) and Noto Naskh Arabic, and both are used here. A serif for classic-1 would mean a new font family in `fonts.lock.json`; I recommend against it, because the research favours system-safe sans faces and the bundle is already ATS-clean.
- `template.typ` needs the geometry above: page margins, the three type scales, the rule weights, and the two-line entry structure. The prototype's CSS is the reference for every number.
- Nothing else in the contract moves: same three ids, same section labels from `doc.*`, same page model.

## Verified on this box (real output, not asserted)
- `node templates/proto-v2/build.mjs` → 6 documents.
- Each renders to a 1-page A4 PDF. `pdffonts`: 0 Type 3, 0 non-embedded; English documents use only NotoSans-Regular/Bold; Arabic documents use NotoNaskhArabic Regular/SemiBold plus NotoSans-Regular for Latin runs. No fallback face appears.
- `pdftotext` returns a real text layer with the contact line and section labels in reading order.
- The three contact sheets were viewed after the last build.

## v2.1 changes (second review round)

- Leading: English 1.47 / 1.48 / 1.45, Arabic 1.6 / 1.62 / 1.55. Body stays 10.5 pt (10 pt in compact).
- Page footer on 2+ pages: 0.5 pt hairline 4.5 mm above the paper edge, name and `n / N` at 7.5 pt in
  `#8A8A8A`; the bottom margin grows by 9 mm so body text never reaches it.
- Keep-together: a role header never ends a page; an employer group may break between roles.
- Continuation roles: 10 pt indent and a 1 pt hairline on the inline-start edge.
- Skill groups: label on its own line ending in a colon, keywords on the next line.
- Arabic: `NotoNaskhArabic-Bold` is in the font set and is now used for entry titles; section headings
  stay Regular, +1 pt, with a 0.8 pt rule.
- One accent per document: the name in clean, structure in classic and compact.

## Colour and footer, per the 21:12 ruling

- Role line `#141414` (18.42:1 on white), contact line `#333333` (12.63:1), separators `#4A4A4A`
  (8.86:1), dates `#4A4A4A` (8.86:1), footer `#575757` (7.23:1), bullet glyph `#6B6B6B` (5.33:1,
  a glyph, not text). Every text element is at or above 7:1; the accent never carries a body line.
- One accent per document: the name in `clean-1` (`#0F766E`, 5.47:1 at 24 pt, large-text AA is 3:1);
  structure only in `classic-1` (masthead rule) and `compact-1` (section rules).
- Arabic section headings are **Bold** (ruling of 21:12, reversing the earlier Regular ruling), +1 pt
  with a 0.8 pt rule. Entry titles are Bold in both scripts, so Arabic now has the same two levels as
  English.
- Footer on 2+ pages only, from the contract's own strings: `label.page`, `label.pageOf` and
  `footer.digitChars` (contracts v1.0.43), so Arabic reads `صفحة 1 من 2` and English `Page 1 of 2`.
  Placement: 0.5 pt hairline 4.5 mm above the paper edge, 7.5 pt text on the baseline 0.5 mm below the
  margin; the bottom margin grows by 9 mm so body text never reaches the band.

## Accent default, per the 21:14 ruling

- The default accent is **ink** (`#141414`). Name, structure and rules are all ink by default in every
  template; there is no teal by default.
- The accent stays a user-selectable option (colour picker in the app) and the token stays in the
  contract. The picked colour only ever lands on the name and on rules, never on body text, so the
  worst case for a bad pick is a heading, not a paragraph.
- A picker needs two floors: 3:1 against paper for the name (large text) and 3:1 for rules (non-text
  graphics). Below that the UI should say so rather than accept it silently.
- Measured after the change, all three looks, both scripts: name 18.42:1, role 18.42:1, contact
  12.63:1, employer 12.63:1, dates 8.86:1, separators 8.86:1, footer 7.23:1, bullet glyph 5.33:1.
  No span in the six review documents is still in teal.
