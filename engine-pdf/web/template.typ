#let data = json(bytes(sys.inputs.at("data")))
#let lvl = int(sys.inputs.at("level", default: "0"))
#let foot = int(sys.inputs.at("foot", default: "0"))
#let tpl = data.templateId
#let isr = data.dir == "rtl"
// v2 look (lane G redesign): per-template numbers. Arabic values differ only where the script needs it.
#let P = (
  "clean-1": (name: (24pt, 23pt), role: (10pt, 11pt), contact: 8.5pt, sec: (9.5pt, 12pt), track: 0.085em, body: 10.5pt, lead: (0.756em, 0.886em), secgap: 12pt, entrygap: 7pt, bulletgap: 2.6pt, margin: 15),
  "classic-1": (name: (26pt, 24pt), role: (10pt, 11pt), contact: 8.5pt, sec: (10pt, 12.5pt), track: 0.09em, body: 10.5pt, lead: (0.766em, 0.906em), secgap: 13pt, entrygap: 7.5pt, bulletgap: 2.8pt, margin: 18),
  "compact-1": (name: (20pt, 20pt), role: (8.5pt, 9.5pt), contact: 8pt, sec: (9pt, 11.5pt), track: 0.078em, body: 10pt, lead: (0.736em, 0.836em), secgap: 9pt, entrygap: 5.5pt, bulletgap: 2pt, margin: 14),
  "minimal-1": (name: (22pt, 21pt), role: (10pt, 11pt), contact: 8.5pt, sec: (9.5pt, 12pt), track: 0.085em, body: 10.5pt, lead: (0.836em, 0.966em), secgap: 16pt, entrygap: 13pt, bulletgap: 3pt, margin: 22),
  "executive-1": (name: (26pt, 24pt), role: (10pt, 11pt), contact: 8.5pt, sec: (9.5pt, 12pt), track: 0.09em, body: 10.5pt, lead: (0.786em, 0.916em), secgap: 14pt, entrygap: 12pt, bulletgap: 2.8pt, margin: 18),
  "boldheaders-1": (name: (23pt, 22pt), role: (10pt, 11pt), contact: 8.5pt, sec: (9.5pt, 12pt), track: 0.085em, body: 10.5pt, lead: (0.756em, 0.886em), secgap: 13pt, entrygap: 10.5pt, bulletgap: 2.6pt, margin: 15),
  "magazine-1": (name: (32pt, 30pt), role: (10pt, 11pt), contact: 8.5pt, sec: (10pt, 12.5pt), track: 0.085em, body: 10.5pt, lead: (0.786em, 0.916em), secgap: 14pt, entrygap: 12pt, bulletgap: 2.8pt, margin: 16),
  "cards-1": (name: (22pt, 21pt), role: (10pt, 11pt), contact: 8.5pt, sec: (9.5pt, 12pt), track: 0.085em, body: 10pt, lead: (0.736em, 0.866em), secgap: 12pt, entrygap: 8pt, bulletgap: 2.4pt, margin: 15),
  "marker-1": (name: (23pt, 22pt), role: (10pt, 11pt), contact: 8.5pt, sec: (10pt, 12.5pt), track: 0.085em, body: 10.5pt, lead: (0.786em, 0.916em), secgap: 13pt, entrygap: 11pt, bulletgap: 2.6pt, margin: 16),
  "organised-1": (name: (22pt, 21pt), role: (10pt, 11pt), contact: 8.5pt, sec: (9.5pt, 12pt), track: 0.085em, body: 10.5pt, lead: (0.786em, 0.916em), secgap: 12pt, entrygap: 10pt, bulletgap: 2.4pt, margin: 16),
  "creative-1": (name: (23pt, 22pt), role: (10pt, 11pt), contact: 8.5pt, sec: (9.5pt, 12pt), track: 0.085em, body: 10.5pt, lead: (0.786em, 0.916em), secgap: 12pt, entrygap: 10.5pt, bulletgap: 2.6pt, margin: 15),
  "twotone-1": (name: (28pt, 26pt), role: (10pt, 11pt), contact: 8.5pt, sec: (9.5pt, 12pt), track: 0.085em, body: 10.5pt, lead: (0.786em, 0.916em), secgap: 12pt, entrygap: 11pt, bulletgap: 2.6pt, margin: 15),
  "band-1": (name: (23pt, 22pt), role: (10pt, 11pt), contact: 8.5pt, sec: (9.5pt, 12pt), track: 0.085em, body: 10.5pt, lead: (0.786em, 0.916em), secgap: 12pt, entrygap: 10.5pt, bulletgap: 2.6pt, margin: 15),
  "bandcolour-1": (name: (24pt, 23pt), role: (10pt, 11pt), contact: 8.5pt, sec: (9.5pt, 12pt), track: 0.085em, body: 10.5pt, lead: (0.786em, 0.916em), secgap: 12pt, entrygap: 10.5pt, bulletgap: 2.6pt, margin: 15),
  "framed-1": (name: (26pt, 24pt), role: (10pt, 11pt), contact: 8.5pt, sec: (10pt, 12.5pt), track: 0.085em, body: 10.5pt, lead: (0.786em, 0.916em), secgap: 12pt, entrygap: 10.5pt, bulletgap: 2.6pt, margin: 16),
).at(data.templateId, default: none)
// Level 3 is maximum compression: every look comes down to one dense floor, so a look's roomier defaults cannot cost a page when the user asks for fewer pages. Gaps never exceed the clean-1 values and leading never exceeds it either; the 1em floor above headings still applies on top.
#let P = if lvl >= 3 { (
  name: (calc.min(P.name.at(0), 24pt), calc.min(P.name.at(1), 23pt)), role: P.role, contact: P.contact, sec: P.sec, track: P.track, body: P.body,
  lead: (calc.min(P.lead.at(0), 0.756em), calc.min(P.lead.at(1), 0.886em)),
  secgap: calc.min(P.secgap, 12pt), entrygap: calc.min(P.entrygap, 7pt), bulletgap: P.bulletgap, margin: P.margin) } else { P }
#let L = (i) => if isr { i.at(1) } else { i.at(0) }
#let pad = if lvl >= 3 { 0.3 } else { 1.0 }
#let off = (compact: -3, normal: 0, relaxed: 4).at(data.style.margins, default: 0)
#let mx0 = calc.max(12, P.margin + off) * 1mm
#let mxb = if lvl >= 2 { calc.min(mx0, 12mm) } else { mx0 }
#let band-look = tpl in ("band-1", "bandcolour-1", "creative-1")
#let mx = if tpl == "cards-1" { calc.max(mxb, 15mm) } else if band-look or tpl == "twotone-1" { calc.max(mxb, 14.5mm) } else if tpl in ("boldheaders-1", "marker-1", "magazine-1") { calc.max(mxb, 12.3mm) } else { mxb }
#let my = if lvl >= 2 { 12mm } else { calc.max(12mm, mx0 - 4mm) }
#let scale = data.style.fontSizeScale
#let body = if lvl >= 3 { calc.min(10pt, P.body) } else { P.body * scale }
#let gap = if lvl >= 1 { 0.6 } else { 1.0 }
// Spacing floor (v1.0.27): a section heading and an entry heading keep at least one body line (1em of the body size) above them at EVERY level.
#let floor = body
#let ink = rgb("#141414")
#let muted = rgb("#4A4A4A")
#let c333 = rgb("#333333")
#let bulcol = rgb("#6B6B6B")
#let hair = rgb("#BDBDBD")
#set document(title: data.header.name.map(r => r.text).join(), author: (), keywords: if sys.inputs.at("tplhash", default: none) == none { () } else { ("tpl-" + sys.inputs.at("tplhash"),) })
#let accent = rgb(data.style.accent)
#let colour-look = tpl in ("boldheaders-1", "magazine-1", "cards-1", "marker-1", "framed-1")
#let white = rgb("#FFFFFF")
// reversed: the header text sits inside a colour fill and is painted white
#let reversed = tpl in ("bandcolour-1", "twotone-1")
#let tt-skip = tpl == "twotone-1" and data.sections.len() > 0 and data.sections.at(0).kind == "summary"
#let dg(n, chars) = str(n).clusters().map(c => chars.clusters().at(int(c))).join()
// Footer (v2.1): hairline, document name on the start edge, "Page k of N" on the end edge; only on CVs of 2 or more pages. It sits inside the existing bottom margin (no extra margin, so 1-page capacity is unchanged).
#let footer-fn = context {
  let total = counter(page).final().first()
  let f = data.at("footer", default: none)
  if f != none and total > 1 {
    let here = counter(page).get().first()
    let nm = data.header.name.map(r => r.text).join()
    block(width: 100%, breakable: false, inset: (top: 1.6mm))[
      #line(length: 100%, stroke: 0.5pt + hair)
      #v(1.2mm)
      #text(size: 7.5pt, top-edge: "cap-height", bottom-edge: "baseline", fill: rgb("#575757"))[#grid(columns: (1fr, auto), column-gutter: 8pt, nm, [#f.page #dg(here, f.digitChars) #f.of #dg(total, f.digitChars)])]
    ]
  }
}
#let fx = calc.max(0mm, calc.min(6mm, mx - 12.2mm))
#let fy = calc.max(0mm, calc.min(5mm, my - 12.2mm))
#set page(paper: if data.page == "Letter" { "us-letter" } else { "a4" }, margin: (x: mx, top: my + (if lvl >= 3 { 0.3mm } else { 1.0mm }), bottom: my + (if foot == 1 { 5.2mm } else { 1.2mm })), footer: footer-fn, footer-descent: 0mm, background: if tpl == "framed-1" { context { let w = page.width; let h = page.height; place(top + left, dx: mx - fx, dy: my - fy, rect(width: w - 2 * (mx - fx), height: h - 2 * (my - fy) - 1mm, stroke: 0.6pt + accent)) } })
#set text(font: ("Noto Sans", "Noto Naskh Arabic", "Noto Emoji"), size: body, lang: data.locale, dir: if isr { rtl } else { ltr }, fill: rgb("#1A1A1A"))
#let bl = L(P.lead) - (if lvl >= 1 { 0.08em } else { 0em })
#set par(leading: L(P.lead) - (if lvl >= 1 { 0.08em } else { 0em }), spacing: P.bulletgap * gap, justify: false)
#let rs(r) = if r.at("isolate", default: false) { "\u{2066}" + r.text + "\u{2069}" } else { r.text }
#let wa-end = regex("^(|.*\\s)(\u{0648}|\u{05D5}) $")
#let runstr(runs) = {
  let out = ()
  let i = 0
  while i < runs.len() {
    let r = runs.at(i)
    let t = rs(r)
    let m = if i + 1 < runs.len() { t.match(wa-end) } else { none }
    if m == none {
      out.push(t)
      i += 1
    } else {
      let nx = runs.at(i + 1)
      out.push(m.captures.at(0))
      if nx.at("isolate", default: false) {
        out.push(box(m.captures.at(1) + " " + rs(nx)))
      } else {
        let w = nx.text.match(regex("^([^ ]+)( .*)?$"))
        if w == none { out.push(box(m.captures.at(1) + " " + nx.text)) } else {
          out.push(box(m.captures.at(1) + " " + w.captures.at(0)))
          if w.captures.at(1) != none { out.push(w.captures.at(1)) }
        }
      }
      i += 2
    }
  }
  out.join()
}
#let sect-title(t, wrapped: false, idx: 0) = {
  let sz = L(P.sec)
  let lab = if isr { text(size: sz, weight: "bold", fill: ink)[#t] } else { text(size: sz, weight: "bold", fill: ink, tracking: P.track)[#smallcaps(t)] }
  // the first heading under a header panel sits closer to it: the panel already separates the sections
  let sg = if band-look and idx == 1 { 0.5 } else { 1.0 }
  let above = if wrapped { 0pt } else { (calc.max(P.secgap * gap, floor) + bl) * sg }
  if tpl == "classic-1" {
    block(above: above, below: 4pt * gap, breakable: false, sticky: true, width: 100%)[
      #align(center)[#box(stroke: (bottom: 0.8pt + accent), inset: (bottom: if lvl >= 1 { if isr { 2.5pt } else { 1.5pt } } else if isr { 4pt } else { 2pt }))[#lab]]
    ]
  } else if tpl == "compact-1" {
    block(above: above, below: 3.5pt * gap, breakable: false, sticky: true, width: 100%)[
      #lab
      #v(if isr { 2.5pt } else { 0.5pt })
      #line(length: 100%, stroke: 1.1pt + accent)
    ]
  } else if tpl == "minimal-1" {
    block(above: above, below: 4pt * gap, breakable: false, sticky: true, width: 100%)[#text(size: sz, weight: "bold", fill: ink)[#t]]
  } else if tpl == "executive-1" {
    block(above: above, below: 4pt * gap, breakable: false, sticky: true, width: 100%)[
      #line(length: 100%, stroke: 0.8pt + accent)
      #v(if isr { 3pt } else { 2pt })
      #lab
    ]
  } else if tpl == "boldheaders-1" {
    block(above: above, below: 4pt * gap, breakable: false, sticky: true, width: 100%, fill: accent, inset: (x: 6pt, y: (if isr { 4pt } else { 3pt }) * pad))[
      #text(size: sz, weight: "bold", fill: white, tracking: if isr { 0pt } else { P.track })[#if isr { t } else { smallcaps(t) }]
    ]
  } else if tpl == "magazine-1" {
    let dc = data.at("footer", default: (digitChars: "0123456789")).digitChars
    let no = if idx > 0 { text(size: sz, weight: "bold", fill: accent)[#(if idx < 10 { dc.clusters().at(0) } else { "" })#dg(idx, dc)#(" ")] } else { none }
    block(above: above, below: 4pt * gap, breakable: false, sticky: true, width: 100%)[
      #if no == none { lab } else { [#no #h(6pt) #lab] }
      #v(if isr { 2pt } else { 0pt })
      #line(length: 100%, stroke: 0.6pt + hair)
    ]
  } else if tpl == "bandcolour-1" {
    block(above: above, below: 4pt * gap, breakable: false, sticky: true, width: 100%)[
      #lab
      #v(if isr { 2.5pt } else { 1.5pt })
      #line(length: 100%, stroke: 0.8pt + accent)
    ]
  } else if tpl == "marker-1" {
    block(above: above, below: 4pt * gap, breakable: false, sticky: true, width: 100%)[
      #grid(columns: (auto, 1fr), column-gutter: 6pt, align: horizon, box(width: 7pt, height: 7pt, fill: accent), lab)
      #v(if isr { 3pt } else { 2pt })
      #line(length: 100%, stroke: 2pt + accent)
    ]
  } else {
    block(above: above, below: 4pt * gap, breakable: false, sticky: true, width: 100%)[
      #lab
      #v(if isr { 2pt } else { 0pt })
      #line(length: 100%, stroke: (if isr { 0.8pt } else { 0.6pt }) + rgb("#D6D6D6"))
    ]
  }
}
#let contact(c) = {
  let k = c.runs.at(0).at("kind", default: "")
  let t = runstr(c.runs)
  let raw = c.runs.map(r => r.text).join()
  if k == "phone" { box(t) } else if k == "email" { link("mailto:" + raw)[#t] } else if k == "url" { link(if raw.starts-with("http") { raw } else { "https://" + raw })[#t] } else { t }
}
#let has-photo = sys.inputs.at("photo", default: "0") == "1"
#let pdef = (:).at("x", default: none)
#let pshape = sys.inputs.at("pshape", default: "default")
#let psize = float(sys.inputs.at("psize", default: "22")) * 1mm
#let photo-box() = {
  let sh = if pshape == "default" { "square" } else { pshape }
  box(width: psize, height: psize, clip: true, radius: if sh == "circle" { psize / 2 } else if sh == "rounded" { 3mm } else { 0pt }, image("/photo.img", width: psize, height: psize, fit: "cover"))
}
// photo at the header end of a header row (single-column looks); the masthead keeps its text, the photo sits on the inline-end side in both scripts
#let with-photo(x) = if has-photo { grid(columns: (1fr, auto), column-gutter: 10pt, x, photo-box()) } else { x }
#let masthead = [
#text(size: L(P.name), weight: "bold", top-edge: "bounds", fill: if reversed { white } else if colour-look { ink } else { accent })[#runstr(data.header.name)]
#if "headline" in data.header [
  #v(0.8 * bl)
  #text(size: L(P.role), fill: if reversed { white } else { ink })[#runstr(data.header.headline)]
]
#v(0.7 * bl)
#let contacts-line = data.header.contacts.map(contact).join(text(fill: if tpl == "framed-1" or reversed { white } else { muted })[#(if isr { "   •   " } else { "   ·   " })])
#if tpl == "framed-1" [
  #block(width: 100%, fill: accent, inset: (x: 6pt, y: 4pt), above: 0pt, below: 0pt)[#text(size: P.contact, fill: white)[#contacts-line]]
] else [
  #text(size: P.contact, fill: if reversed { white } else { c333 })[#contacts-line]
]
]
#let band-fill = if tpl == "bandcolour-1" { accent } else if tpl == "creative-1" { rgb("#EDEDED") } else { rgb("#F2F2F2") }
#let bpad = 0pt
#let bset = if tpl == "creative-1" { 8pt } else { 6pt }
#let banded(x) = block(width: 100%, fill: band-fill, inset: (x: bpad, top: 6.5pt * pad, bottom: 5pt * pad), outset: (x: bset), above: 0pt, below: 0pt)[#x]
#let with-photo-start(x) = if has-photo { grid(columns: (auto, 1fr), column-gutter: 10pt, align: horizon, photo-box(), x) } else { x }
#let tt-body = if tt-skip { data.sections.at(0).items.map(it => it.lines.map(l => runstr(l.runs)).join(" ")).join(parbreak()) } else { "" }
#if tpl == "twotone-1" [
  #block(width: 100%, fill: accent, inset: (x: 6pt, top: calc.max(9pt * pad, 4pt), bottom: calc.max(11pt * pad, 8pt)), outset: (x: 6pt), above: 0pt, below: 0pt)[
    #with-photo(masthead)
    #if tt-skip [
      #v(7pt * pad)
      #text(size: L(P.sec), weight: "bold", fill: white, tracking: if isr { 0pt } else { P.track })[#if isr { data.sections.at(0).title.text } else { smallcaps(data.sections.at(0).title.text) }]
      #v(0.6 * bl)
      #text(size: body + 1pt, fill: white)[#tt-body]
    ]
  ]
  #v(2pt * pad)
] else if band-look [
  #banded(with-photo-start(masthead))
] else if tpl == "classic-1" [
  #align(center)[#masthead]
  #v(4pt)
  #line(length: 100%, stroke: 1pt + accent)
] else if tpl == "magazine-1" [
  #with-photo(masthead)
  #v(4pt * pad)
  #line(length: 100%, stroke: 2pt + accent)
] else [#with-photo(masthead)]
#let entry-ct = (it, ix, s) => {
  let emp(x) = { let l = x.lines.find(l => l.role == "subtitle"); if l == none { none } else { l.runs.map(r => r.text).join() } }
  let cont = s.kind == "experience" and ix > 0 and emp(it) != none and emp(s.items.at(ix - 1)) == emp(it)
  let ls0 = it.lines
  // continuation role: the employer line is not repeated (the group already shows it)
  let ls = if cont { ls0.filter(l => l.role != "subtitle") } else { ls0 }
  let fb = ls.position(l => l.role == "bullet")
  let fb = if fb == none { ls.len() } else { fb + 1 }
  let head = ls.slice(0, calc.min(fb, ls.len()))
  let rest = ls.slice(calc.min(fb, ls.len()))
  let keep = calc.min(2, rest.len())
  let mid = rest.slice(0, rest.len() - keep)
  let end = rest.slice(rest.len() - keep)
  let rl(l) = {
    if l.role == "title" { par(text(weight: "bold", fill: ink, runstr(l.runs))) }
    else if l.role == "subtitle" { par(text(fill: c333, runstr(l.runs))) }
    else if l.role == "date" { par(text(size: body - 1pt, fill: muted, { show "\u{2013}": set text(font: "Noto Naskh Arabic"); runstr(l.runs) })) }
    else if l.role == "meta" { par(text(size: body - 1pt, fill: muted, runstr(l.runs))) }
    else if l.role == "bullet" { par(hanging-indent: 11pt, [#h(2pt)#text(fill: bulcol)[•]#h(4pt)#runstr(l.runs)]) }
    else { par(runstr(l.runs)) }
  }
  let ti = head.position(l => l.role == "title")
  let di = head.position(l => l.role == "date")
  let headr = if ti != none and di != none {
    let row = grid(columns: (1fr, auto), column-gutter: 8pt, rl(head.at(ti)), align(horizon, rl(head.at(di))))
    let others = head.enumerate().filter(p => p.at(0) != ti and p.at(0) != di).map(p => p.at(1))
    let sub = others.filter(l => l.role == "subtitle")
    let rest2 = others.filter(l => l.role != "subtitle")
    (row, if sub.len() > 0 { v(bl) }, sub.map(rl).join(), if rest2.len() > 0 { v(bl + P.bulletgap * gap) }, rest2.map(rl).join()).join()
  } else { head.map(rl).intersperse(v(bl)).join() }
  let rls(a) = a.map(l => rl(l)).intersperse(v(bl)).join()
  let abv = calc.max(P.entrygap * gap, floor) + (if ix > 0 { bl } else { 0pt })
  let inner = (
    block(breakable: false, above: if cont or tpl == "cards-1" { 0pt } else { abv }, below: if rest.len() == 0 { 4pt * gap } else { 0pt })[#headr],
    if mid.len() > 0 { block(breakable: true, below: 0pt, above: bl + P.bulletgap * gap)[#rls(mid)] },
    if keep > 0 { block(breakable: false, below: 4pt * gap, above: bl + P.bulletgap * gap)[#rls(end)] },
  ).join()
  if tpl == "cards-1" {
    let e = if isr { "right" } else { "left" }
    block(above: abv, below: 0pt, breakable: true, width: 100%, inset: (x: 0pt, y: 5pt * pad), outset: (x: 7pt), stroke: (left: 0.5pt + hair, right: 0.5pt + hair, top: 0.5pt + hair, bottom: 0.5pt + hair, (e): if cont { 0.5pt + hair } else { 2.5pt + accent }))[#inner]
  } else if cont {
    // 10 pt indent and a 1 pt hairline on the inline-start edge
    let side = if isr { "right" } else { "left" }
    block(above: abv, below: 0pt, breakable: true, width: 100%, inset: ((side): 10pt), stroke: ((side): 1pt + hair))[#inner]
  } else { inner }
}
#let skill-section(s) = {
  // consecutive skills with the same group label share a label line ("Label:") and one keyword line; ungrouped skills are one inline list
  let gl(it) = { let l = it.lines.at(0); if "group" in l { l.group.map(r => r.text).join() } else { none } }
  let segs = ()
  for it in s.items {
    let g = gl(it)
    if segs.len() > 0 and segs.last().g == g { segs.last().items.push(it) } else { segs.push((g: g, items: (it,), label: if g == none { none } else { it.lines.at(0).group })) }
  }
  let ordered = segs.filter(sg => sg.g == none) + segs.filter(sg => sg.g != none)
  ordered.map(sg => {
    let kw = sg.items.map(it => runstr(it.lines.at(0).runs)).join("  ·  ")
    if sg.g == none { block(above: floor, below: 0pt)[#kw] } else {
      block(above: floor, below: 0pt, breakable: false)[#text(weight: if isr { "regular" } else { "bold" }, fill: ink)[#runstr(sg.label):] #v(bl) #kw]
    }
  }).join()
}
// organised-1: the section name sits in a 34 mm gutter, the content in the main column, a hairline between sections.
// Each entry is its own grid row, so a page break lands between entries and never inside one.
#let org-label(t) = block(width: 100%, breakable: false)[#text(size: L(P.sec), weight: "bold", fill: accent, tracking: if isr { 0pt } else { 0.02em })[#t]]
#let org-section(si, s) = {
  let tags = s.items.len() > 0 and s.items.all(it => it.lines.len() == 1 and it.lines.at(0).role == "tag")
  let rule = if si > 0 { block(above: calc.max(P.secgap * gap, floor) + bl, below: 0pt, breakable: false, width: 100%)[#line(length: 100%, stroke: 0.5pt + hair)] } else { none }
  let topgap = if si > 0 { calc.max(P.secgap * gap, floor) + bl } else { calc.max(P.secgap * gap, floor) + bl }
  if rule != none { rule }
  let rowgap = calc.max(P.entrygap * gap, floor) + bl
  if tags {
    block(above: topgap, below: 0pt, breakable: false)[#grid(columns: (34mm, 1fr), column-gutter: 10pt, align: top, org-label(s.title.text), skill-section(s))]
  } else {
    s.items.enumerate().map(p => block(above: if p.at(0) == 0 { topgap } else { rowgap }, below: 0pt, breakable: true)[#grid(columns: (34mm, 1fr), column-gutter: 10pt, align: top,
      if p.at(0) == 0 { org-label(s.title.text) } else { none },
      entry-ct(p.at(1), p.at(0), s))]).join()
  }
}
#for (si, s) in data.sections.enumerate() [#if tpl == "organised-1" [#org-section(si, s)] else [#if not (tt-skip and si == 0) [
  #let tags = s.items.len() > 0 and s.items.all(it => it.lines.len() == 1 and it.lines.at(0).role == "tag")
  #let whole = tags or (s.kind in ("education", "languages") and s.items.len() <= 6)
  #let content = if tags { skill-section(s) } else { s.items.enumerate().map(p => entry-ct(p.at(1), p.at(0), s)).join() }
  #if whole [
    #block(above: (calc.max(P.secgap * gap, floor) + bl) * (if band-look and si == 0 { 0.5 } else { 1.0 }), below: 0pt, breakable: false, width: 100%)[#sect-title(s.title.text, wrapped: true, idx: si + 1)#content]
  ] else [
    #sect-title(s.title.text, idx: si + 1)
    #content
  ]
]
]]
