// Text layer must equal the resolved strings: every section title in the resolved JSON appears in the PDF text with the SAME casing.
// Usage: node casecheck.mjs  (renders every contract + adversarial resolved case in all 3 templates, fit none)
import fs from 'node:fs'; import { execFileSync } from 'node:child_process'; import { renderPdf } from './engine.mjs';
import { CASES, requireCases } from './cases.mjs';
import { workDir } from './workdir.mjs';
const W = workDir('casecheck');
requireCases();
const __dirs = (process.env.CASE_DIRS ? process.env.CASE_DIRS.split(",") : [CASES + "/"]);
for (const __d of __dirs) if (!fs.existsSync(__d) || !fs.readdirSync(__d).some(f => f.endsWith(".resolved.json"))) { console.error("CASE DIRECTORY MISSING OR EMPTY: " + __d + " (a gate that drops a directory it cannot read reports green over a corpus it never examined)"); process.exit(1); }
const dirs = __dirs; let n = 0, bad = 0;
for (const d of dirs) for (const f of fs.readdirSync(d).filter(x => x.endsWith('.resolved.json'))) for (const t of (process.env.TPLS ? process.env.TPLS.split(',') : ['clean-1', 'classic-1', 'compact-1'])) {
  const r = JSON.parse(fs.readFileSync(d + f, 'utf8')); r.templateId = t; fs.writeFileSync(`${W}/cc.pdf`, (await renderPdf(r)).pdf); n++;
  const txt = execFileSync('pdftotext', [`${W}/cc.pdf`, '-'], { encoding: 'utf8' }).replace(/[\u200e\u200f\u202a-\u202e\u2066-\u2069]/g, '');
  const norm = s => s.replace(/[\u200e\u200f\u202a-\u202e\u2066-\u2069]/g, '').replace(/\s+/g, ' ');
  const txtN = norm(txt), words = new Set(txtN.split(' '));
  for (const s of r.sections) { const title = s.title?.text; if (!title) continue; const tN = norm(title).trim();
    if (!txtN.includes(tN)) { bad++; const miss = tN.split(' ').filter(w => !words.has(w)); console.error('CASE/TEXT MISMATCH', f, t, 'title', JSON.stringify(tN), 'missing words', JSON.stringify(miss)); } } }
if (bad || !n) { console.error(bad + ' mismatches in ' + n + ' renders'); process.exit(1); } console.log('CASE CHECK OK (' + n + ' renders, every section title word present exactly as resolved)');
