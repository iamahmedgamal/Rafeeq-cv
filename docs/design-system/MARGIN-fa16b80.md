# Margin gate at fa16b80, chunked (lane G)

Run 13:31 to 13:32, tree /downloads/eng-fa16/engine-pdf/web, engine at fa16b80 (contracts 1.0.63).
Case set: contracts/corpus/expected (14 cases, the pin's case set), not web/cases.
Harness: margincheck.mjs one case at a time (ONLY=<case>), default three looks (clean-1, classic-1, compact-1), three margin modes (compact, normal, relaxed), two fit modes (none, auto) = 18 renders per case.

Result: 14 cases, 252 renders, 0 violations. Every case printed MARGINS OK.

Tightest readings across the run:
- body min bottom 12.1 mm (06-ar-multi-page), against a 12 mm floor
- footer min bottom 8.9 mm (06-ar-multi-page and 11-ar-skill-groups), against an 8 mm floor
- top ink min 12.7 mm, against a 12 mm floor
- sides: no violation, floor 12 mm

Cases whose footer line exists at all (multi-page): 06 and 11. The other twelve report the gate's 99.0 mm sentinel, which means no footer was measured, not a large clearance.

What this closes: the sweep at the tip recorded margin as expectation-only because margin-all.sh runs 14 cases in one process and passes the per-call cap. Chunked per case, it finishes in about 55 seconds of render time and the 1.0.62 readings are no longer the only evidence for this tip.

What it does not cover: only the gate's three default looks. The other sixteen looks have no margin measurement at this tip.

## The sixteen remaining looks, cases 06 and 11

Run 13:33 to 13:34. TPLS split in two batches of eight so each call stayed under the cap: batch A band-1, bandcolour-1, boldheaders-1, cards-1, creative-1, executive-1, framed-1, magazine-1; batch B marker-1, minimal-1, organised-1, sidebar-1, sidebarcolour-1, tabular-1, timeline-1, twotone-1.

Result: 2 cases x 16 looks x 3 margin modes x 2 fits = 192 renders, 0 violations. With the earlier three looks that is all 19 looks on both tightest cases: 228 renders, 0 violations.

Tightest readings on the sixteen: body min bottom 12.0 mm (06, batch A, against a 12 mm floor with a 0.15 mm tolerance), footer min bottom 8.9 mm (06 and 11, batch A, against 8 mm), top ink min 12.0 mm (both cases, against 12 mm with a 0.3 mm tolerance), sides clean.

Nothing is now missing a margin reading on the two cases that carry a footer and the tightest bottom clearance. The other twelve cases are measured on the gate's three default looks only, and none of them produced a footer at all.
