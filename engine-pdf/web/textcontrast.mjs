// Text paint gate: every word in the delivered PDF's text layer must be painted at >= 4.5:1 against the
// background it sits on (panel fill or paper). Catches a heading drawn in a near-background colour.
// Measure: textcontrast.py (word boxes from the text layer, colours from the 200dpi raster).
import fs from 'node:fs'; import path from 'node:path'; import { execFileSync } from 'node:child_process'; import { renderPdf } from './engine.mjs';
import { CASES, requireCases } from './cases.mjs';
import { workDir } from './workdir.mjs';
const W = workDir('textcontrast');
requireCases();
// The accent colours live in the contracts tree, not in this one. Resolve it relative to this file (repo layout:
// engine-pdf/web/../../contracts/tokens.json) or from TOKENS=<path>. A missing tokens file is a named failure, never a
// silent pass, and no path here may point at one machine's working directory.
const hereDir = path.dirname(new URL(import.meta.url).pathname);
const tokensPath = process.env.TOKENS || path.join(hereDir, '..', '..', 'contracts', 'tokens.json');
if (!fs.existsSync(tokensPath)) {
  console.error(`TOKENS MISSING: ${tokensPath}\n  This gate reads the accent colours from contracts/tokens.json. Run it in the repo layout (engine-pdf beside contracts/), or set TOKENS=<path to tokens.json>.`);
  process.exit(1);
}
const T = JSON.parse(fs.readFileSync(tokensPath, 'utf8')).templates.items;
const accents = [...new Set([...Object.values(T).map(v => v.colour || '#141414'), '#141414'])];
const looks = (process.env.TPLS || 'band-1,bandcolour-1').split(',');
const cases = process.env.BCASES ? process.env.BCASES.split(',') : fs.readdirSync(CASES).filter(f => f.endsWith('.resolved.json')).sort().slice(0, 2).map(f => `${CASES}/${f}`);
const MIN = 4.5; let bad = 0, n = 0;
for (const cf of cases) for (const t of looks) for (const a of accents) {
  const r = JSON.parse(fs.readFileSync(cf, 'utf8')); r.templateId = t; r.style = { ...r.style, accent: a };
  fs.writeFileSync(`${W}/tc.pdf`, (await renderPdf(r, { fit: 'none' })).pdf); n++;
  execFileSync('pdftoppm', ['-png', '-r', '200', '-f', '1', '-l', '1', `${W}/tc.pdf`, `${W}/tc`]);
  execFileSync('pdftotext', ['-f', '1', '-l', '1', '-bbox', `${W}/tc.pdf`, `${W}/tc.xhtml`]);
  const out = execFileSync('python3', ['textcontrast.py', `${W}/tc-1.png`, `${W}/tc.xhtml`, a], { encoding: 'utf8' }).trim();
  const min = parseFloat(out.match(/worst ([\d.]+)/)[1]);
  if (!(min >= MIN)) { bad++; console.error('UNPAINTED', cf.split('/').pop(), t, out); }
}
if (bad) { console.error(bad + ' renders with unpainted text in ' + n + ' (need 4.5:1)'); process.exit(1); }
if (!n) { console.error('ZERO RENDERS: this gate examined nothing, so it has nothing to report. Case directory: ' + CASES + '. A sweep over zero renders is a failure, not a pass.'); process.exit(1); }
console.log('TEXT PAINT OK (' + n + ' renders, every word in the text layer >= 4.5:1 against its background)');
