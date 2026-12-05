# Text paint gate across all 19 looks, case 02-en-experienced

Run 13:36 to 13:41, tree /downloads/eng-fa16/engine-pdf/web at fa16b80, case set contracts/corpus/expected.
Gate: textcontrast.mjs, which measures every word in the delivered PDF's text layer against the background it sits on (word boxes from the text layer, colours from a 200 dpi raster). Its default is two looks, so this run split the 19 into four chunks to stay under the per-call cap.

Renders: 6 + 6 + 4 + 3 looks = 19 looks, 418 renders, 0 violations. Every word in every look is at or above 4.5:1 against its background.

What this proves: no look draws text in a colour close to what sits behind it, including the banded and coloured looks (band-1, bandcolour-1, cards-1, framed-1, twotone-1, sidebarcolour-1) and the accent-on-fill looks where white text sits on a coloured block.

What it does not prove: the gate's floor is 4.5:1, the spec's rule is 7:1 for every text element. Nothing in this run measured which looks sit between the two, so "every text element >= 7:1" is still a rule with no measurement behind it at this tip. The gate would need to print the minimum ratio per look, not just pass or fail, before that rule can be called verified.
