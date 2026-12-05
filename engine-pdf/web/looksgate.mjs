// Every look the template registry carries must render.
//
// Why: institutional-1 sat in the contract while failing on all thirteen cases with a Typst error, and nothing in the
// sweep noticed, because every gate renders the looks it is told to render and none of them asked "does every look in
// the registry render at all". A look that cannot build is a defect that ships to a user: the picker offers it and the
// export fails. This gate closes that class: it takes the look ids from web/template.typ itself, renders one case per
// look, and fails naming the look id and the engine's own error text.
//
// usage: node looksgate.mjs [case.resolved.json]      exit 1 if any registry look fails to render
import fs from 'node:fs'; import path from 'node:path'; import { renderPdf } from './engine.mjs';
import { CASES, requireCases } from './cases.mjs';
requireCases();
const here = path.dirname(new URL(import.meta.url).pathname);
const tplSrc = fs.readFileSync(path.join(here, 'template.typ'), 'utf8');
const looks = [...tplSrc.matchAll(/^\s+"([a-z0-9-]+)":\s*\(name:/gm)].map(m => m[1]).sort();
if (looks.length === 0) { console.error('LOOKSGATE FAILED: no look ids parsed out of web/template.typ; the gate examined nothing'); process.exit(1); }
const caseFile = process.argv[2] || path.join(CASES, '02-en-experienced.resolved.json');
if (!fs.existsSync(caseFile)) { console.error(`LOOKSGATE FAILED: case file missing: ${caseFile}`); process.exit(1); }
const base = JSON.parse(fs.readFileSync(caseFile, 'utf8'));
const failed = [];
for (const id of looks) {
  const r = { ...base, templateId: id };
  try {
    const o = await renderPdf(r, { fit: 'none' });
    const buf = Buffer.from(o.pdf || []);
    if (buf.length < 1000 || buf.subarray(0, 4).toString('latin1') !== '%PDF') failed.push({ id, why: `render returned ${buf.length} bytes that are not a PDF` });
  } catch (e) {
    failed.push({ id, why: String(e && e.message ? e.message : e).split('\n').slice(0, 3).join(' | ') });
  }
}
if (failed.length) {
  console.error(`LOOKSGATE FAILED: ${failed.length} of ${looks.length} looks do not render (case ${path.basename(caseFile)})`);
  for (const f of failed) console.error(`  ${f.id}: ${f.why}`);
  process.exit(1);
}
console.log(`LOOKS OK (${looks.length} of ${looks.length} registry looks render, case ${path.basename(caseFile)})`);
