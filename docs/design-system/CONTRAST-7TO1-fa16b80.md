# The 7:1 rule against what the looks actually paint

Measured 13:42 to 13:43 at fa16b80, case 02-en-experienced (all 19 looks) and case 01-ar-experienced (4 looks). Method: the engine's own text-paint measurement (textcontrast.py: word boxes from the text layer, colours from a 200 dpi raster, background = modal colour of the word's own row), run per look from outside the tree, plus a copy that ignores the bullet so the worst word can be seen on its own.

## Result

- Worst element in all 19 looks, both scripts: the bullet glyph `•`, at 5.33:1. Same number in every look because it is one colour on paper.
- Worst word in each look, bullets excluded: clean-1 7.11 (the `·` contact separator), classic-1 7.23 (`·`), cards-1 7.11 (`·`), compact-1 5.92 (`·`), sidebar-1 / sidebarcolour-1 / bandcolour-1 / twotone-1 / framed-1 8.86 (the date text). Arabic case: 8.86 on the date text in clean-1, compact-1, sidebar-1.
- Every body word, heading and date measured at or above 7.11:1 except the `·` separator in compact-1 at 5.92.

## Why the numbers can be trusted

The measured 8.86 reproduces `#4A4A4A` on white exactly (8.86), and 5.33 reproduces `#6B6B6B` exactly (5.33). The method lands on the palette values it should, so the bullet reading is a real 5.33, not a sampling artifact.

One genuine artifact to keep separate: the `·` separator reads 5.92 in compact-1 while the same glyph reads 7.11 to 7.23 elsewhere. That is a one-pixel mark at a smaller size, and antialiasing never lets it reach full ink. It is a measurement limit on tiny marks, not a contrast change in the design.

## What this means for the rule

"Every text element >= 7:1" is false as written, in two ways: the bullet is 5.33 everywhere, and one separator reading falls under 7 by measurement.

Options, with their costs:
1. Scope the rule to words (headings, body, dates, labels) and exempt non-word marks (bullet, contact separator) by name, requiring >= 4.5:1 for them, which the existing gate already enforces. No visual change.
2. Darken the bullet from `#6B6B6B` to `#595959`, which is exactly 7.00:1, and leave the rule alone. Cost: bullets get heavier in every look, and the marker becomes closer in weight to the text it introduces.
3. Lower the rule to 4.5:1 for everything, which throws away the headroom the design already has: body text is at 8.86, not 5.

Option 1 is what the evidence supports, because the two marks that miss are punctuation, not text. Option 2 is defensible if the number is to stay absolute. Option 3 is not: it would accept a design that is currently far better than it claims.

No rule was changed and no look was touched.
