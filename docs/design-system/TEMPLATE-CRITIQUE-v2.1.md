# v2.1 templates — second critique round, four passes, verdicts, what changed

Round two ran on the v2.1 build: the three looks, both scripts, real length. Two 2-page cases (one
English with real private content, one Arabic senior fintech case written for layout testing) and two
1-page cases. Every number below is measured from the rendered PDFs with `pdftohtml -xml -zoom 1`,
`pdffonts` and `pdfinfo`. Items from round one that are still open are listed at the end.

## Pass 1 — senior graphic designer

| # | Finding | Severity | Verdict |
|---|---|---|---|
| 1.1 | The accent sat on the role line. At 10 pt a teal line under a 24 pt name reads as a link, not as hierarchy. | high | **take** — accent moved to the name; role line is `#333333`. |
| 1.2 | Keeping a whole employer group together cost 17% of page 1: the block moved whole and left a hole. | high | **take, rule changed** — an entry header never ends a page (`break-after:avoid` on the role row and on the employer line), but the group may break between roles. Page 1 fill went from 70% back to 98%. |
| 1.3 | A continuation role (same employer, no employer line) was indistinguishable from a new employer. | medium | **take** — 10 pt indent plus a 1 pt hairline on the inline-start edge, both scripts. |
| 1.4 | In a skill group the label ran into the first keyword: "Commercial & Account Management Key Account Management · …". | medium | **take** — label on its own line, ending with a colon. |
| 1.5 | `classic-1` and `compact-1` spent the accent twice (name and rules). | medium | **take** — name is ink in both; one accent use per document. |
| 1.6 | Page 2 of the English case opens with two orphan bullets from the previous role. | low | **skip** — pulling the whole role back would reopen the gap 1.2 just closed; two lines at the top of a page is normal CV practice. |

## Pass 2 — HR / recruiter, six-second skim, Egypt and Gulf, both scripts

| # | Finding | Severity | Verdict |
|---|---|---|---|
| 2.1 | Line length is 90 characters at 10.5 pt on 15 mm margins (the reference CV the user sent: 94). Still too long for a skim. | high | **skip here, escalate** — I tested 17 mm margins: 90 characters, no change, because body size drives the measure. 70–85 needs 11 pt body or 22 mm+ margins, which costs about a page. Architect's call, with a rendered comparison. |
| 2.2 | Arabic section headings are Regular (architect's ruling) while entry titles now carry Bold, so the two levels nearly tie. | medium | **partial** — Arabic headings +1 pt and a 0.8 pt rule; closing it fully needs Bold headings, which is the ruling to revisit, not mine to reverse. |
| 2.3 | Arabic skill labels were the same weight as the keywords, so a group read as two unrelated lines. | medium | **take** — colon added, label stays Regular. |
| 2.4 | The Arabic 2-page case began page 2 with two skill groups whose heading had been left on page 1. | high | **take** — short sections (inline lists and skill groups) now keep together; verified whole. |
| 2.5 | A second page under a third full still reads as padding. | medium | **skip** — content-driven. The editor's fit-to-pages advice is the right place to raise it, not the template. |
| 2.6 | Dates: "Present" and "حتى الآن" both hold, month names in both scripts. | none | **keep** |

## Pass 3 — Arabic typographer

| # | Finding | Severity | Verdict |
|---|---|---|---|
| 3.1 | Entry titles came out in Naskh SemiBold only because weight 700 mapped to the 600 face; the document had no true Bold. | high | **take** — `NotoNaskhArabic-Bold.ttf` registered (it is in `fonts.lock.json`). Arabic PDFs now carry Regular + Bold only; SemiBold is gone, which matches the font set. |
| 3.2 | A colon closing a right-aligned Arabic label line leaves a mark at the margin. | low | **skip** — it closes a label, it does not cut a sentence. |
| 3.3 | Arabic leading 1.6 at 10.5 pt. | none | **keep** — inside the measured 1.4–1.6 window for naskh without diacritics, and it reads well over two pages. |
| 3.4 | Latin runs (emails, tool names, C++) inside Arabic lines stay isolated. | none | **keep** — checked in the text layer, not by eye. |
| 3.5 | Bullets sit at the right with a hanging indent; wrapped lines align under the text, not under the bullet. | none | **keep** — verified on the crop. |
| 3.6 | The Arabic name is the only coloured element. | low | **keep** — one place where colour earns its place. |

## Pass 4 — ATS parser, measured on the v2.1 PDFs

| # | Finding | Severity | Verdict |
|---|---|---|---|
| 4.1 | Type 3 fonts: 0 in all six PDFs. | none | **keep** |
| 4.2 | English: NotoSans Regular + Bold, embedded and subset. Arabic: NotoNaskhArabic Regular + Bold, NotoSans for Latin runs. | none | **keep** |
| 4.3 | Raw extraction order on the English 2-page case is correct: header, summary, then each role with its date on the same line as its title, bullets in place. | none | **keep** |
| 4.4 | Arabic text layer carries bidi controls: 47 LRE / 52 RLE / 99 PDF over two pages, about 23/26/50 per page against 35/27/62 on the shipped one-page Arabic template. | high | **escalate, unchanged** — Chrome RTL output, affects the product today. |
| 4.5 | The page footer is drawn by the paginator, not by the document body. In this prototype it is stamped after layout, so it extracts at the end of each page. | low | **note** — prototype artefact, disclosed; a real engine writes it into the page frame. |
| 4.6 | A role title and its date extract on one line, which is what a parser wants to pair. | none | **keep** |

## What changed in the build

1. Accent: one use per document — the name in `clean-1`, structure in `classic-1` and `compact-1`; role line ink.
2. Leading: English 1.47 / 1.48 / 1.45 (was 1.34 / 1.36 / 1.3); Arabic 1.6 / 1.62 / 1.55.
3. Keep-together: an entry header never ends a page; an employer group may break between roles.
4. Continuation roles: 10 pt indent plus a 1 pt hairline bracket.
5. Skill groups: label on its own line with a colon; Arabic labels Regular.
6. Short sections (inline lists, skill groups) keep whole.
7. Arabic section headings +1 pt and a 0.8 pt rule, still Regular.
8. `NotoNaskhArabic-Bold.ttf` registered; SemiBold dropped from the Arabic PDFs.
9. Page footer on 2+ pages: hairline, name, `n / N`, drawn per page by the paginator.
10. Dates: month names in both scripts (already in v2).

## Round-one items still open

- 1.4 `classic-1` breaks the left edge on every section title — still the weakest look for scanning, still kept on purpose.
- 1.5 The hairline at about 1.4:1 — still a whisper, still a ghost on a cheap laser.
- 2.2 The personal-details block sits above the summary — market convention, kept.
- 3.6 / 4.3 Bidi control characters in Arabic PDFs — escalated to the architect, unchanged, now measured per page.
- Round-one 2.3 (skills as one inline line) is superseded: labelled groups are now the form, after the reference CV showed the pattern.

## Is an Arabic CV for a senior role convincing at a glance?

Mostly, and less than the English one. What carries it: the name, the role line, a summary that names
the sector, five dated roles with employers and places, then education and skills. What weakens it: at a
glance the Arabic page has no bold except the name and the entry titles, and section headings are
Regular by ruling, so hierarchy rests on 1 pt size steps and a hairline. The English page gets bold
titles and reads more decisively. The fix is either Bold Arabic headings (the architect's ruling) or a
larger heading step. Everything else — dates, digits, bullets, Latin runs, the employer bracket — holds
in Arabic as well as in English.

## Round three — the 21:12 feedback, measured

| # | Finding | Severity | Verdict |
|---|---|---|---|
| 5.1 | "The name colour and the role/contact text are faded." Measured in the rendered PDF: role line was `#333333` at 12.63:1 and contact `#4A4A4A` at 8.86:1, both already above 7:1. What actually read as faded were the separators at `#9A9A9A` (2.81:1) and the footer at `#8A8A8A` (3.45:1). | high | **take** — role `#141414` (18.42:1), contact `#333333` (12.63:1), separators `#4A4A4A` (8.86:1), footer `#575757` (7.23:1). No text element below 7:1; the accent stays on the name and on structure, never on a body line. |
| 5.2 | Arabic headings were Regular, so Arabic had one fewer hierarchy level than English. | high | **take, per ruling** — Arabic headings are Bold now (reverses the earlier Regular ruling), +1 pt with a 0.8 pt rule. |
| 5.3 | Page numbers had no contract wording. | none | **resolved by the contract** — v1.0.43 adds `label.page`, `label.pageOf` and `footer.digitChars`; the prototype now draws exactly those strings, and only when pages >= 2. |

| 5.4 | The name carried the accent colour by default, which reads as a brand mark on a document that should be the candidate's, not the app's. | high | **take, per ruling 21:14** — default accent is ink `#141414`; name, structure and rules are all ink. The accent stays user-selectable and stays in the contract. Measured: name 18.42:1, no teal span left in any of the six review documents. |
