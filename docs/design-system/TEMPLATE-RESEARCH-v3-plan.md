# v3 template set (8-10 looks) — research plan and seed sources

Scope from the 21:12 brief: 8-10 templates, each in Arabic and English, genuinely different layouts,
each with an optional photo slot, each with an ATS note and a plain variant as default. Real
top-rated designs as the source, not invented.

## Layout families to cover, one template each

| Family | What it is | Photo slot |
|---|---|---|
| single column | the safest, closest to today's clean-1 | small square, top right of the header block, mirrors in RTL |
| two-column sidebar | left sidebar (right in RTL) with contacts, skills, languages; main column for roles | circle at the sidebar top |
| header band | full-width tinted band carrying name, role and contacts | square inside the band, inline-start edge |
| timeline | dates in a left rail with a hairline rule, roles to the right | none by default; optional square in the header |
| minimal | almost no rules, wide margins, type-led | none by default |
| executive | serif or wide-tracked caps, one accent, senior roles first | square, top inline-end |
| creative but ATS-safe | one accent block or a colour rail, still one column of text | circle, header inline-start |
| compact | densest setting, for 2-page CVs that must fit | small square, header inline-end |

## Photo contract needs, for the architect (one page, to write before any port)

- field: `photo` on the document (already `header.photo` in the resolved schema, currently null)
- source: bytes plus mime, client-side only, never uploaded
- size: rendered box in mm per layout, with the crop aspect (1:1 square, 1:1 circle)
- crop: centre crop, focal point optional, no distortion
- placement tokens: `photo.slot` = header-start | header-end | sidebar-top | band-inline-start, and the
  RTL mirror of each; `photo.shape` = square | circle | rounded; `photo.size` = mm
- no photo: the block closes up, no empty frame, no placeholder rule; verified per layout
- ATS: every photo layout ships a plain variant as the default; the photo variant is flagged in the UI
  as "may be read differently by some screeners", and the photo itself is never in the text layer

## Seed sources from the first pass (need the primary pages, not listicles)

The first search returned mostly comparison listicles. The next pass must fetch the vendors' own
template galleries and cite those URLs directly:
- canva.com (resume templates gallery)
- novoresume.com/templates
- zety.com/resume-templates
- enhancv.com/resume-templates
- resume.io/resume-templates
- overleaf.com/latex/templates (the academic/executive end)
- europass (the EU institutional end, which classic-1 already echoes)
- Gulf/Egypt: one Arabic template source plus one regional recruiter guide, cited

Comparison reading that is worth keeping as secondary:
- https://slategit.com/blog/resume-builder-tools-ats-safe-canva-zety-novoresume
- https://applycove.com/blog/two-column-resume-ats/
- https://www.toptal.com/resume/en-gb/cv-templates/two-column
- https://www.parwazio.com/ar/cv-templates (Gulf, Arabic)

## Order of work

1. Research pass with cited URLs, one "taken from" note per layout family.
2. Photo contract page for the architect.
3. Build the eight layouts in both scripts, placeholder silhouette only.
4. Four critique passes, same method as v2.1.
5. Contact sheets per template: Arabic and English, with and without a photo.
