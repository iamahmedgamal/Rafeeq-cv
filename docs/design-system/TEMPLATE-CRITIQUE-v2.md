# v2 templates — four critique passes, verdicts, and what changed

Ahmed asked whether the templates are right, and what could be better. Four passes below, each run
against the actual rendered sheets (`G-v2-{clean,classic,compact}.png`) and the actual PDFs, not
against intentions. Every item ends in take or skip, with the reason. Numbers are measured.

## Pass 1 — senior graphic designer

| # | Finding | Severity | Verdict |
|---|---|---|---|
| 1.1 | `compact-1` spent the accent twice: the role line and every section rule. Two accent roles in one document is decoration, not hierarchy. | high | **take** — role line is now ink, accent only on the section rules |
| 1.2 | The employer line was set smaller and lighter than the job title (`−0.5 pt`, muted). At a glance the company disappears, and in the Gulf market the company is the first filter. | high | **take** — employer line is now body size at `#333333`, one step under the title, not two |
| 1.3 | The bullets were drawn dots (CSS pseudo-element), which print as commas at 10 pt and carry no character. | medium | **take** — real `•` glyph at the same colour, hanging indent kept |
| 1.4 | `classic-1` breaks the left edge on every section title. Centred titles look institutional, which is the point, but they cost scan speed. | medium | **skip** — it is the identity of that template and the reason it exists; recorded as the weakest of the three |
| 1.5 | The hairline under `clean-1` titles is `#D6D6D6`, about 1.4:1 against paper. On a cheap office laser it prints as a ghost line. | low | **skip** — it is meant to be a whisper, and a darker rule starts competing with the title; the size and weight already carry the hierarchy |
| 1.6 | Both pages end around half height on a one-page CV, so the composition reads top-heavy. | low | **skip** — page fill is a property of the CV's content, not the template; padding it out would be worse |

## Pass 2 — HR / recruiter, six-second skim, Egypt and Gulf, Arabic and English

| # | Finding | Severity | Verdict |
|---|---|---|---|
| 2.1 | Numeric dates (`01/2022 – 06/2024`) are read as day/month by half the region and month/day by the other half. Month names remove the doubt. | high | **take in the mock, flagged for the engine** — sample now shows `Jan 2022 – Jun 2024` and `يناير 2022 – يونيو 2024`. The template cannot format dates; the engine does. Recommendation to the architect: month names, not `MM/YYYY`. Source: Jobscan's date-format advice (ATS formatting mistakes). |
| 2.2 | The first screenful is personal details, then summary, then the job history. In Egypt and the Gulf that order is conventional and expected, but it pushes the most recent role below the fold. | medium | **skip** — removing it would fight the market; instead personal details are now one inline line instead of five, which lifts the experience block about 40 pt |
| 2.3 | Skills as one inline line is hard to scan for keywords. | medium | **skip for now** — a multi-column skill block is the classic ATS trap (Jobscan: no columns); the inline list is the safe form and the words are still real text |
| 2.4 | The contact line carries no city for the role, only for the CV. Gulf recruiters filter on current location. | low | **skip** — place is already on every entry line |

## Pass 3 — Arabic typographer

| # | Finding | Severity | Verdict |
|---|---|---|---|
| 3.1 | The Latin middot `·` was used as the separator inside Arabic lines. It is a Latin mark doing an Arabic job. | medium | **take** — Arabic documents now separate with `•` |
| 3.2 | The Arabic name was set in SemiBold. The font set carries Regular and Bold for Naskh; SemiBold exists only in this mock. | high | **take, per the architect's ruling** — Arabic headings are Regular, hierarchy comes from size and the rule. The name keeps weight because it is display size, not body |
| 3.3 | Arabic body at 10.5 pt on 1.55 leading. Measured floor for print naskh is 10–11 pt, and 1.4–1.5 without diacritics. | none | **keep** — inside the measured window. Source: LearnType's Arabic readability test |
| 3.4 | No letter-spacing, no small caps, no text-transform anywhere in Arabic. | none | **keep** — Arabic does not letterspace and has no case |
| 3.5 | Latin runs (`C++`, emails, URLs) inside Arabic lines reorder without isolation. | high | **take (already in)** — each contact item and each inline segment is isolated as one LTR unit; verified in the text layer |
| 3.6 | The Arabic text layer carries bidi control characters (see 4.3). They are invisible to a reader but they are in the extraction. | high | **escalate, not mine to fix** — the shipped product's Arabic PDFs carry them too (measured below) |

## Pass 4 — ATS parser check (measured on the PDFs)

Commands: `pdftotext -raw`, `pdftotext`, `pdffonts`, `pdfinfo`.

| # | Finding | Severity | Verdict |
|---|---|---|---|
| 4.1 | With the drawn dots, `pdftotext -raw` returned every bullet **after** the whole document (bullets for Experience came out below Languages). Any parser reading the content stream in order would attach the achievements to the wrong section. | critical | **take — fixed.** With a real `•` glyph the raw order is correct: `Key Account Manager Jan 2022 – Jun 2024 / Orange Egypt · Cairo / • Managed 40 key accounts…` |
| 4.2 | Fonts: 0 Type 3, 0 non-embedded in all six PDFs; English uses Noto Sans Regular/Bold only; Arabic uses Noto Naskh Regular/SemiBold plus Noto Sans for Latin runs. | none | **keep** |
| 4.3 | The Arabic text layer contains bidi control characters: 35 `U+202A`, 27 `U+202B`, 62 `U+202C` in `clean-v2.ar.pdf`. **The shipped Arabic template carries the same marks** (21 / 24 / 45), so this is a property of Chrome's RTL PDF output, not of the redesign. | high | **escalate to the architect** — it affects the current product today; a parser that does not strip isolates can fail to match Arabic keywords |
| 4.4 | Section labels extract in the typed case (`Personal details`, `Experience`), not upper case, because the design uses small caps rather than `text-transform`. | none | **keep** — this is the architect's rule and it holds |
| 4.5 | One column, no text in headers or footers, no tables, contact details in the body as text. | none | **keep** |

## Should a template go?

No, but rank them. `clean-1` is the default and the safest for both readers and parsers. `compact-1`
is the density choice and still reads cleanly. `classic-1` is the weakest of the three for scanning
because every section title breaks the left edge; it survives because it is the institutional look
that universities and Europass still ship, and because Ahmed asked for three. If the set is ever cut
to two, `classic-1` is the one to drop.

## What changed in the build since the first sheets

1. Bullets: real `•` glyph, hanging indent, no absolute positioning. Fixes the raw extraction order.
2. Employer line: body size, `#333333`.
3. `compact-1`: role line ink, so the accent is used once, on structure.
4. Arabic separators: `•` instead of `·`.
5. Arabic headings: Regular weight (architect's ruling), hierarchy by size and rule.
6. Section titles: small caps plus letter-spacing, typed case preserved in the text layer.
7. Entry gaps: 1em floor (architect's ruling) — 10.5 pt clean/classic, 10 pt compact. The earlier
   density figure is revised: with the 1em floor the same CV now ends at 58% of page height in
   `compact-1` against 66% in `clean-1` (English), about 12% more content per page, not 11%.
8. Sample dates: month names, in both languages.

Everything above was re-rendered and re-measured after the change; the contact sheets attached with
this note are from that build.
