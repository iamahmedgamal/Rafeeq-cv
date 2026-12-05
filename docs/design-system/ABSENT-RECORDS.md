# Records that are not here, and what regenerating them needs

Five records from lane G are absent on purpose. This note says what each one
was, why it could not be rebuilt, and what has to exist before it can be made
again. It is the only part of the lane's loss that can be closed without the
original files.

Nothing here is a to-do for the app. These are design records; the app does not
read them.

## 1. DESIGN-SYSTEM.md, 18,979 bytes

What it was: the design system document. Colour, type, spacing, radius,
elevation, motion, icons, RTL rules, component specs, the severity rules, the
templates and their exact template.typ numbers, the ATS view, fitting to a page
target, and the open root-direction note. It was hand-written at 16:11 on
2026-12-04 and amended about twenty times that evening.

Why it is absent: it was never written by a single command. The base was
authored, then edited in place over four hours. The rebuild came out 65 bytes
long after removing one section that a retried command had inserted twice.

What regeneration needs: no engine and no renders. It is a document, so it has
to be written again by a person, from the records that survived:
STYLE-SURFACE-SPEC.md, TEMPLATE-SPEC-v2.md and the shipped screens. Anyone
doing that should read the section list in the archived transcript rather than
invent structure.

## 2. TEMPLATE-SPEC-v3.md, 19,016 bytes

What it was: the template specification, sections 1 to 14, including the
expressive set, the colour rules, the ATS numbers for the nineteen layouts, the
registry-as-source rule, and the verification scope correction.

Why it is absent: the rebuild reproduced sections 1 to 14 and came out 783
bytes short. One later amendment did not reproduce against the rebuilt text.

What regeneration needs: nothing external. The document is text; the missing
part is an amendment that can be recovered from the archived transcript and
re-applied by hand against a copy whose sections are known good. The earlier
revision already in docs/ (TEMPLATE-SPEC-v3-b49496bb.md, 10,681 bytes) is a
starting point but is not the final state.

## 3. FS2-AUDIT.md, 7,958 bytes

What it was: the audit at font scale 2.0. Thirty-eight renders across the
nineteen looks, measured for ink margins, collisions, characters lost and the
tightest word gaps, with a correction round after the rail-column follow-up.

Why it is absent: the document was computed from PDFs, not written as text. The
transcript carries the script, not the numbers it produced, and the renders are
gone with the sandbox.

What regeneration needs, in order:
1. An engine tree at the revision under audit, with its contracts and the five
   PDF fonts from contracts/fonts.lock.json, and npm ci in both places.
2. The two engine copies the audit was run against: the one with the P map
   doubled and the one with rbody at 17 pt. Both were made by editing the
   template in a throwaway copy; the edits are in the transcript.
3. build/render-syn.mjs pointed at each copy to produce the 38 renders.
4. build/fs2audit3.py over those renders. Remember it is not size-verified.

## 4. TEMPLATE-RESEARCH-v3.md, 3,894 bytes

What it was: the research note the expressive set came from, with the sources
for each layout and a photo column per layout.

Why it is absent: it was assembled from eight fetched research pages kept in a
temporary directory (novoresume, enhancv, europass, novo, parwazio, resumeio,
zety, overleaf) and then edited twice. The fetched pages are gone; the
transcript has the assembly, not the sources.

What regeneration needs: the eight pages fetched again and the assembly re-run.
Expect the result to differ from the original, because the pages are live and
have changed since 2026-12-04. If it is regenerated, it should be marked as a
new reading with its date, not presented as the old file.

## 5. build/tokens.mjs, 15,411 bytes

What it was: the generator that reads contracts/tokens.json and writes
tokens.css, Color.kt, Dimens.kt, Type.kt, Theme.kt and tokens.resolved.json.

Why it is absent: the rebuild came out 8 bytes long. Eight bytes is small
enough to look harmless and large enough to be a wrong constant.

What regeneration needs: the contracts it reads (contracts/tokens.json and
contracts/fonts.lock.json), and a re-application of the edits from the
transcript against a base that is known good. Unlike the four above, this one
can be checked objectively: run it and compare its outputs against the
generated files the app already carries.
