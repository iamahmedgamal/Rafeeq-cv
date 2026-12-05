// Every glyph a PDF draws must resolve to a character through its font's ToUnicode CMap.
//
// Why: the text layer is what a reader, an importer or a search box sees. A glyph that the CMap does not name is drawn
// on the page and invisible to every client that has no fallback. poppler falls back to the font's own glyph names and
// recovers the character; pdf.js has no fallback and drops it. So a missing CMap entry is a silent, client-dependent
// loss: it looked like "pdf.js drops Arabic letters" until it was measured, and the marks were gone for every pdf.js
// reader while poppler printed them.
//
// This gate reads the delivered PDF, not the render pipeline: it parses each font's ToUnicode CMap, walks the content
// streams for the codes actually drawn, and fails on any drawn code that the CMap does not map to at least one
// character. It reports the code, the font subset it belongs to, the page, and the line it sits on (rebuilt from the
// codes around it), so a failure names a place on a page and not just a number.
//
// usage: node glyphcheck.mjs <file.pdf> [...]        exit 1 on any unresolved glyph
import fs from 'node:fs'; import zlib from 'node:zlib';
const hexToStr = h => { let s = ''; for (let i = 0; i + 4 <= h.length; i += 4) { const u = parseInt(h.slice(i, i + 4), 16); if (u) s += String.fromCharCode(u); } return s; };
function parsePdf(buf) {
  const d = buf.toString('latin1'); const objs = new Map();
  for (const m of d.matchAll(/(\d+)\s+0\s+obj/g)) objs.set(+m[1], m.index + m[0].length);
  const raw = n => { const p = objs.get(n); if (p === undefined) return null; const sm = /stream\r?\n/.exec(d.slice(p, p + 8000)); if (!sm) return { head: d.slice(p, p + 2000), body: null }; const head = d.slice(p, p + sm.index); const L = /\/Length\s+(\d+)/.exec(head); if (!L) return { head, body: null }; let body = Buffer.from(d.slice(p + sm.index + sm[0].length, p + sm.index + sm[0].length + (+L[1])), 'latin1'); if (/\/FlateDecode/.test(head)) { try { body = zlib.inflateSync(body); } catch { body = null; } } return { head, body }; };
  const dicts = new Map(); for (const n of objs.keys()) dicts.set(n, raw(n));
  return { d, dicts };
}
function parseCMap(t) {
  const s = t.toString('latin1'); const map = new Map();
  for (const blk of s.matchAll(/beginbfchar([\s\S]*?)endbfchar/g)) for (const m of blk[1].matchAll(/<([0-9A-Fa-f]+)>\s*<([0-9A-Fa-f]*)>/g)) map.set(parseInt(m[1], 16), m[2]);
  for (const blk of s.matchAll(/beginbfrange([\s\S]*?)endbfrange/g)) for (const m of blk[1].matchAll(/<([0-9A-Fa-f]+)>\s*<([0-9A-Fa-f]+)>\s*<([0-9A-Fa-f]*)>/g)) { const lo = parseInt(m[1], 16), hi = parseInt(m[2], 16); for (let i = lo; i <= hi; i++) if (m[3]) map.set(i, (parseInt(m[3], 16) + (i - lo)).toString(16).padStart(4, '0')); }
  return map;
}
let failures = 0;
for (const file of process.argv.slice(2)) {
  const buf = fs.readFileSync(file); const { d, dicts } = parsePdf(buf);
  // font resource name -> {subset, cmap}
  const fontRes = new Map();
  for (const [n, o] of dicts) {
    if (!o || !o.head || !/\/Type\s*\/Font/.test(o.head)) continue;
    const tu = /\/ToUnicode\s+(\d+)\s+0\s+R/.exec(o.head);
    const base = /\/BaseFont\s*\/([#\w+.,-]+)/.exec(o.head);
    const wide = /\/Identity-[HV]/.test(o.head) || /\/Subtype\s*\/Type0/.test(o.head);
    fontRes.set(n, { subset: base ? base[1] : 'obj' + n, wide, cmap: tu ? parseCMap(dicts.get(+tu[1]).body || Buffer.from('')) : null });
  }
  // page font dictionaries: /Font << /f1 4 0 R ... >>
  const resName = new Map(); // resource name -> font obj
  for (const [, o] of dicts) { if (!o || !o.head) continue; const fm = /\/Font\s*<<([\s\S]*?)>>/.exec(o.head); if (!fm) continue; for (const m of fm[1].matchAll(/\/([A-Za-z0-9]+)\s+(\d+)\s+0\s+R/g)) resName.set(m[1], +m[2]); }
  // content streams in document order
  const contents = [];
  for (const [n, o] of [...dicts].sort((a, b) => a[0] - b[0])) { if (!o || !o.body) continue; const t = o.body.toString('latin1'); if (/(^|[\s\]])BT[\s]/.test(t) && /Tf/.test(t) && !/begincmap/.test(t)) contents.push({ n, t }); }
  const unresolved = []; let drawn = 0;
  for (const { n, t } of contents) {
    let cur = null; let line = '';
    const toks = t.matchAll(/\/([A-Za-z0-9]+)\s+[\d.]+\s+Tf|(<[0-9A-Fa-f\s]*>)\s*Tj|(\[[^\]]*\])\s*TJ|(T\*|Td|TD|Tm)/g);
    for (const m of toks) {
      if (m[1]) { cur = resName.get(m[1]); continue; }
      if (m[4]) { line = ''; continue; }
      const decodeLiteral = lit => {
        const out = [];
        for (let i = 0; i < lit.length; i++) {
          const c = lit[i];
          if (c === '\\') {
            const oct = /^[0-7]{1,3}/.exec(lit.slice(i + 1));
            if (oct) { out.push(parseInt(oct[0], 8)); i += oct[0].length; continue; }
            const nxt = lit[i + 1]; const simple = { n: 10, r: 13, t: 9, b: 8, f: 12 };
            out.push(nxt in simple ? simple[nxt] : nxt.charCodeAt(0)); i++; continue;
          }
          out.push(c.charCodeAt(0));
        }
        return out;
      };
      const codesOf = operand => {
        const out = [];
        const re = /\(((?:\\.|[^\\()])*)\)|<([0-9A-Fa-f\s]*)>/g; let m2;
        while ((m2 = re.exec(operand))) {
          if (m2[1] !== undefined) out.push(...decodeLiteral(m2[1]));
          else { const hex = m2[2].replace(/\s+/g, ''); for (let k = 0; k + 2 <= hex.length; k += 2) out.push(parseInt(hex.slice(k, k + 2), 16)); }
        }
        return out;
      };
      const chunks = m[2] !== undefined ? [m[2]] : [m[3]];
      const bytes = chunks.flatMap(ch => codesOf(ch));
      const wide = fontRes.get(cur)?.wide;
      const codes = [];
      if (wide) for (let k = 0; k + 1 < bytes.length; k += 2) codes.push((bytes[k] << 8) | bytes[k + 1]);
      else codes.push(...bytes);
      for (const code of codes) {
        const font = fontRes.get(cur); if (!font || !font.cmap) continue;
        drawn++;
        const u = font.cmap.get(code);
        if (u && u !== '0000') { line += hexToStr(u); continue; }
        unresolved.push({ obj: n, subset: font.subset, code: '0x' + code.toString(16).padStart(4, '0'), line: line.slice(-40) });
      }
    }
  }
  if (drawn === 0) { failures++; console.error(`GLYPHCHECK FAIL ${file}: no drawn glyphs found; the gate examined nothing (content streams: ${contents.length}, fonts: ${fontRes.size}, resources: ${resName.size})`); continue; }
  if (unresolved.length) {
    failures++;
    console.error(`GLYPHCHECK FAIL ${file}: ${unresolved.length} of ${drawn} drawn glyphs resolve to no character`);
    const byFont = new Map(); for (const u of unresolved) { const k = u.subset + ' in content stream ' + u.obj; byFont.set(k, (byFont.get(k) || []).concat(u)); }
    for (const [k, list] of byFont) { const codes = [...new Set(list.map(x => x.code))]; console.error(`  ${k}: ${list.length} drawn glyph(s), ${codes.length} distinct code(s): ${codes.slice(0, 12).join(' ')}${codes.length > 12 ? ' ...' : ''}  line ends "${list[0].line}"`); }
  } else console.log(`glyphcheck OK ${file} (${drawn} drawn glyphs, all resolve)`);
}
if (failures) process.exit(1);
