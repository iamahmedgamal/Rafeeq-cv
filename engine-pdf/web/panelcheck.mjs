// Panel clearance gate: text inside a header panel must stay inside that panel's fill, at every fit level,
// with a short and with a five-line summary. Measure: panelcheck.py (panel extent from a column of pure fill,
// then the lowest white text row above the panel's bottom edge).
import fs from 'node:fs'; import { execFileSync } from 'node:child_process'; import { renderLevel } from './engine.mjs';
const MIN = 1.5; // mm
const CASES = (process.env.PCASES || '/tmp/adv2/06-ar-multi-page.resolved.json,/tmp/adv2/02-en-experienced.resolved.json').split(',');
const LOOKS = (process.env.TPLS || 'twotone-1').split(',');
const LONG = 'مدير حساب بخبرة ٥ سنوات في إدارة العملاء لدى Orange Egypt وVodafone، حققت زيادة 25% في الإيرادات باستخدام SQL وC++ وCRM، وخدمت أكثر من ٤٠ حسابًا رئيسيًا بقيمة 3.5 مليون جنيه، وخفضت معدل فقدان العملاء بنسبة 12% خلال عام واحد، وقدت فريقًا من ٨ أشخاص في أربع محافظات.';
let bad = 0, n = 0; const skip = new Set();
for (const cf of CASES) for (const look of LOOKS) for (const mode of ['short', 'long']) for (const lvl of [0, 1, 2, 3]) {
  const r = JSON.parse(fs.readFileSync(cf, 'utf8')); r.templateId = look;
  const s0 = r.sections.find(s => s.kind === 'summary');
  if (s0 && mode === 'long') { const it = s0.items[0]; const l0 = it.lines[0]; it.lines = [{ ...l0, runs: l0.runs.slice(0, 1).map(x => ({ ...x, text: LONG })) }]; }
  const o = await renderLevel(r, lvl); fs.writeFileSync('/tmp/pn.pdf', o.pdf); n++;
  execFileSync('pdftoppm', ['-png', '-r', '200', '-f', '1', '-l', '1', '/tmp/pn.pdf', '/tmp/pn']);
  const out = execFileSync('python3', ['panelcheck.py', '/tmp/pn-1.png'], { encoding: 'utf8' }).trim();
  if (out.startsWith('nopanel')) { skip.add(look); continue; }
  const clear = parseFloat((out.match(/clearance_mm (-?[\d.]+)/) || [])[1]);
  if (!(clear >= MIN)) { bad++; console.error('TIGHT', cf.split('/').pop(), look, mode, 'lvl', lvl, out); }
  else if (process.env.VERBOSE) console.log('ok', look, mode, 'lvl', lvl, out);
}
if (bad) { console.error(bad + ' panel clearance failures in ' + n + ' renders (need ' + MIN + ' mm)'); process.exit(1); }
console.log('PANEL CLEARANCE OK (' + n + ' renders, text stays inside the panel, worst >= ' + MIN + ' mm' + (skip.size ? ', skipped no-panel looks: ' + [...skip].join(',') : '') + ')');
