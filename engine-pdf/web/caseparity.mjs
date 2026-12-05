// A corpus case shipped in web/cases must be byte-identical to the golden in contracts/corpus/expected.
//
// Why: the shipped case set was copied out of the contracts corpus, and one of the 13 shared cases (zz-extreme) arrived
// with a leaf changed: its 82-character LinkedIn URL had become "linkedin.com/in/test-user". Nothing noticed, because no
// gate compares the two trees, so for that case the sweep has been rendering a weaker input than the contract freezes -
// the very long URL the case exists to stress was gone, and the PDF came out 403 bytes smaller than the pinned render.
// The pin is what finally showed it: a digest that would not reproduce from any commit.
//
// This gate compares the shared names only: the other shipped cases are the adversarial QA set, which the contracts do
// not carry. It exits 77 when the corpus is not present beside the tree, so a checkout without contracts cannot pass by
// examining nothing.
//
// usage: node caseparity.mjs
import fs from 'node:fs'; import path from 'node:path';
import { CASES, requireCases } from './cases.mjs';
requireCases();
const here = path.dirname(new URL(import.meta.url).pathname);
const corpus = path.join(here, '../../contracts/corpus/expected');
if (!fs.existsSync(corpus)) { console.error('CASE PARITY SKIPPED (contracts corpus not present at ' + corpus + ': nothing examined)'); process.exit(77); }
let same = 0, diff = 0, checked = 0;
const bad = [];
for (const f of fs.readdirSync(CASES).filter(x => x.endsWith('.resolved.json'))) {
  const golden = path.join(corpus, f);
  if (!fs.existsSync(golden)) continue;
  checked++;
  const a = fs.readFileSync(path.join(CASES, f)), b = fs.readFileSync(golden);
  if (a.equals(b)) { same++; continue; }
  diff++;
  // Name the differing leaves, so a failure says what drifted rather than that something did.
  const ja = JSON.parse(a.toString('utf8')), jb = JSON.parse(b.toString('utf8'));
  const flat = (o, p = '', out = {}) => { if (o && typeof o === 'object') { for (const [k, v] of Object.entries(o)) flat(v, p + '/' + k, out); } else out[p] = o; return out; };
  const fa = flat(ja), fb = flat(jb);
  const leaves = [...new Set([...Object.keys(fa), ...Object.keys(fb)])].filter(k => JSON.stringify(fa[k]) !== JSON.stringify(fb[k]));
  bad.push({ f, leaves: leaves.slice(0, 3).map(k => `${k}: shipped ${JSON.stringify(fa[k])} vs golden ${JSON.stringify(fb[k])}`) });
}
if (!checked) { console.error('CASE PARITY SKIPPED (no shipped case name matches a corpus golden: nothing examined)'); process.exit(77); }
if (diff) { for (const b of bad) console.error('CASE DRIFTED FROM THE CORPUS GOLDEN', b.f, b.leaves.join(' | ')); console.error(diff + ' of ' + checked + ' shared cases differ'); process.exit(1); }
console.log('CASE PARITY OK (' + checked + ' shipped cases identical to their corpus goldens)');
