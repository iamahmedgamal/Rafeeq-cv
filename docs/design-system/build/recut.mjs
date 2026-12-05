// Render-digest harness for a CV engine tree. Lane G, design.
//
//   node recut.mjs <engine-root> <case-dir> <out.json> [budget-seconds] [looks.csv]
//
//   engine-root    a tree that has web/engine.mjs, e.g. /downloads/eng-fa16/engine-pdf
//   case-dir       the corpus directory holding <case>.resolved.json
//   out.json       digest map { case: { look: sha256 } }; rerun the same command to resume
//   budget         seconds to run before pausing and writing what it has (default 90)
//   looks.csv      optional comma list; default: every look id in the newest pin-*.json
//
// The digest is sha256 of the PDF after normalise-pdf.mjs, because PDFs are not byte-stable.
// Compare two runs by joining on case and look; identical digests mean identical pages.
import fs from 'node:fs'; import crypto from 'node:crypto'; import { execFileSync } from 'node:child_process'; import path from 'node:path';
const [ROOT, CASE_DIR, OUT, budgetArg, looksArg] = process.argv.slice(2);
if (!ROOT || !CASE_DIR || !OUT) { console.error('usage: node recut.mjs <engine-root> <case-dir> <out.json> [budget] [looks.csv]'); process.exit(2); }
const NORM = process.env.NORMALISE || '/downloads/eng67/engine-pdf/web/normalise-pdf.mjs';
if (!fs.existsSync(NORM)) { console.error('normaliser missing: ' + NORM + ' (set NORMALISE=path)'); process.exit(2); }
const FALLBACK_LOOKS = ['clean-1','classic-1','compact-1','minimal-1','executive-1','boldheaders-1','magazine-1','cards-1','marker-1','organised-1','creative-1','twotone-1','band-1','bandcolour-1','sidebar-1','sidebarcolour-1','timeline-1','framed-1','tabular-1'];
function looksFromPin() {
  const pins = fs.readdirSync('/downloads').filter(f => /^pin-.*\.json$/.test(f)).map(f => path.join('/downloads', f)).sort((a,b) => fs.statSync(b).mtimeMs - fs.statSync(a).mtimeMs);
  for (const p of pins) { try { const j = JSON.parse(fs.readFileSync(p,'utf8')); const ids = j.looks ? Object.keys(j.looks) : []; if (ids.length) return ids; } catch {} }
  return FALLBACK_LOOKS;
}
const looks = looksArg ? looksArg.split(',').map(s => s.trim()).filter(Boolean) : looksFromPin();
const { renderPdf } = await import(`${ROOT}/web/engine.mjs`);
const state = fs.existsSync(OUT) ? JSON.parse(fs.readFileSync(OUT)) : {};
const cases = fs.readdirSync(CASE_DIR).filter(f => f.endsWith('.resolved.json')).map(f => f.replace('.resolved.json','')).sort();
const budget = Number(budgetArg || 90); const t0 = Date.now();
const done = () => Object.values(state).reduce((a,o) => a + Object.keys(o).length, 0);
for (const c of cases) { state[c] = state[c] || {};
  for (const look of looks) { if (state[c][look]) continue;
    if ((Date.now()-t0)/1000 > budget) { fs.writeFileSync(OUT, JSON.stringify(state)); console.log('paused', c, look, 'done', done(), 'of', cases.length*looks.length); process.exit(0); }
    const r = JSON.parse(fs.readFileSync(`${CASE_DIR}/${c}.resolved.json`,'utf8')); r.templateId = look;
    try { const o = await renderPdf(r, { fit:'none' }); fs.writeFileSync('/tmp/recut-x.pdf', o.pdf);
      state[c][look] = execFileSync('node',[NORM,'/tmp/recut-x.pdf']).toString().trim().split(/\s+/)[0];
    } catch (e) { state[c][look] = 'ERROR:' + String(e.message).slice(0,60); }
  }
}
fs.writeFileSync(OUT, JSON.stringify(state));
console.log('complete', done(), 'of', cases.length*looks.length, 'looks', looks.length, 'cases', cases.length);
