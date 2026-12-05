# The render block in the engine input: the exact shape the web side must produce and read

For the template fork lane, 2026-12-05. The Android side already produces and carries this shape (commit 48387bf); this
file is the shape itself, so the web side does not have to rediscover it. Contract: `contracts/resolved-cv.schema.json`
and `contracts/cv.schema.json`, `$defs/Render`.

## One name, one place

- In the document, the block is `cvs[i].render` (optional).
- In the engine input (the resolved CV JSON the renderer compiles against), the block is the **top-level `render`**, the
  same object, unchanged. There is no second name for it anywhere: not `renderSnapshot`, not `snapshot`, not `style`.
- Absent means the document predates the block: the renderer then falls back to the template, exactly as before.

## The object, for `clean-1` at fit level 0, A4, ltr, fontSizeScale 1.0

```json
{
  "schema": 1,
  "fitLevel": 0,
  "templateId": "clean-1",
  "templateHash": "108bf253ff6c",
  "page": { "width": "210mm", "height": "297mm" },
  "size": {
    "name":    { "ltr": "24pt", "rtl": "23pt" },
    "role":    { "ltr": "10pt", "rtl": "11pt" },
    "contact": "8.5pt",
    "sec":     { "ltr": "9.5pt", "rtl": "12pt" },
    "track":   "0.085em",
    "body":    "10.5pt",
    "lead":    { "ltr": "0.756em", "rtl": "0.886em" },
    "secgap":  "12pt",
    "entrygap": "7pt",
    "bulletgap": "2.6pt"
  },
  "margins": { "top": "13mm", "bottom": "13.2mm", "start": "15mm", "end": "15mm" },
  "rail": { "dropped": true },
  "accent": "#141414",
  "inputs": { "footer": false, "dir": "ltr", "fontSizeScale": 1.0 }
}
```

A look with a rail (`sidebar-1`) carries its numbers instead of `dropped: true`, and its start margin includes the rail:

```json
"margins": { "top": "13mm", "bottom": "13.2mm", "start": "80mm", "end": "14mm" },
"rail": { "dropped": false, "width": "58mm", "gap": "8mm", "pad": "4mm", "textWidth": "50mm", "body": "8.5pt", "contact": "8.5pt" }
```

A band look (`band-1`, `bandcolour-1`, `creative-1`) adds one more object, with the derived numbers already resolved:

```json
"band": { "reversed": false, "fill": "#F2F2F2", "padding": "0pt", "outset": "6pt",
          "insetTop": "6.5pt", "insetBottom": "9pt", "marginFloor": "14.5mm", "sectionGapMul": 0.5 }
```

`fill` is the accent for `bandcolour-1`, `#EDEDED` for `creative-1`, `#F2F2F2` otherwise. `outset` is 8pt for
`creative-1` and 6pt otherwise. At fit level 3 the insets are scaled (top 1.95pt, bottom stays 9pt).

## Types: which values are strings with units, and which are not

| Values | Type | Notes |
| --- | --- | --- |
| `page.width`, `page.height`, `margins.*`, `rail.width`, `rail.gap`, `rail.pad`, `rail.textWidth`, `band.marginFloor` | string, `mm` | `"15mm"`, `"13.2mm"`: no space, no `calc`, no expression |
| `size.*` (except the pairs), `rail.body`, `rail.contact`, `band.padding`, `band.outset`, `band.insetTop`, `band.insetBottom` | string, `pt` or `em` | `track` and `lead` are `em`; everything else `pt` |
| `size.name`, `size.role`, `size.sec`, `size.lead` | object `{ "ltr", "rtl" }` | both keys always present; every look differs between them |
| `schema` (1), `fitLevel` (0-3) | integer | |
| `band.sectionGapMul`, `inputs.fontSizeScale` | number, not a string | `0.5`, `1.4` |
| `rail.dropped`, `band.reversed`, `inputs.footer` | boolean | |
| `inputs.dir` | string | `"ltr"` or `"rtl"`, from the CV locale |
| `templateId`, `templateHash`, `accent` | string | hash is the first 12 hex of the template's sha256; accent is `#RRGGBB` |

## The rules the engine must apply

1. **When `render` is present, the page comes from it.** The renderer must not read `style`, the template's look table or
   the template's margin constants for anything the block carries. `style` stays in the input for the values the block
   does not cover (date format, digits, photo shape and size).
2. **A present block must be complete.** Refuse a partial block (fail the render with the missing paths named) and never
   fill a missing value with a default. Required sets, from the schema: top level `schema, fitLevel, templateId,
   templateHash, page, size, margins, rail, accent, inputs`; `page: width, height`; `size: name, role, contact, sec,
   track, body, lead, secgap, entrygap, bulletgap`; each of `size.name/role/sec/lead`: `ltr, rtl`; `margins: top, bottom,
   start, end`; `rail: dropped` (and `width, gap, pad, textWidth, body, contact` when it is not dropped); `inputs: footer,
   dir, fontSizeScale`; `band: reversed, fill, padding, outset, insetTop, insetBottom, marginFloor, sectionGapMul`.
3. **Unknown keys are kept, never rejected.** A field a newer build wrote must survive an older build: forward
   compatibility is deliberate (contract commit 858a2bf).
4. **The stored numbers are the ones used.** They are already resolved: fit-level compression is baked in (level 3 caps
   name at 24/23pt, lead at 0.756/0.886em, secgap 12pt, entrygap 7pt, body 10pt; level 2 collapses the sides to 12mm and
   keeps each look's own floor, 15mm cards, 14.5mm band and twotone, 12.3mm boldheaders, marker, magazine), and the body
   is already scaled by `fontSizeScale` at levels 0-2. Nothing is recomputed at render time.
5. **`templateHash` must match the template that compiles.** If the block records `108bf253ff6c` and the engine's
   template is a different revision, the block and the document disagree: that is a refusal, not a silent retune.

## Where the numbers come from (Android reference)

`android/core/src/main/kotlin/cv/core/RenderSnapshot.kt`, `build()`: the margin arithmetic mirrors `template.typ` lines 35
to 67 line for line, the size row is the look's row after level compression, and the rail and band numbers are read from
the template text. `RenderSnapshotTest` pins every one of them against the real template.

## Parity expectation

The web tree's `template.typ` is `3a92eb78`; the Android asset is `108bf253` (the reference revision, and the one
`PdfBundle.TEMPLATE_SHA_PREFIX` expects). The web tree takes `108bf253`, never the reverse. Once both read the block,
the same document must produce the same block, and the same block must produce the same page on both engines: the block
is the place that sameness can be checked byte for byte, before any PDF is compared.
