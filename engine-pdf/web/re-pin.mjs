// Re-pin: render every corpus case in every registry look and record the normalised digest of the delivered PDF.
//
// The pin answers one question for a reviewer: did the bytes this build produces change, and where. It is not a gate
// (a changed digest is not a failure, a changed digest nobody looked at is), so it lives beside the gates and is run
// when a change is expected to move the output.
//
// usage: node re-pin.mjs [--looks a,b] [--fit none|auto] [--target N] [--compare old-pin.json] [--write FILE]
import fs from 'node:fs'; import path from 'node:path'; import crypto from 'node:crypto';
import { renderPdf, templateHash } from './engine.mjs';
import { execFileSync } from 'node:child_process';
// normalise-pdf.mjs runs its own CLI on import, so it is called as a program rather than imported.
const normaliseDigest = file => execFileSync('node', [path.join(here, 'normalise-pdf.mjs'), file], { encoding: 'utf8' }).trim().split(/\s+/)[0];
import { workDir } from './workdir.mjs';
import { CASES, requireCases } from './cases.mjs';

const arg = (name, dflt) => { const i = process.argv.indexOf('--' + name); return i > 0 ? process.argv[i + 1] : dflt; };
const here = path.dirname(new URL(import.meta.url).pathname);
requireCases();
const tplSrc = fs.readFileSync(path.join(here, 'template.typ'), 'utf8');
const allLooks = [...tplSrc.matchAll(/^\s+"([a-z0-9-]+)":\s*\(name:/gm)].map(m => m[1]).sort();
const looks = (arg('looks', '') ? arg('looks', '').split(',') : allLooks);
// The authoritative case set is contracts/corpus/expected: web/cases is a copy of it and is checked against it by
// caseparity.mjs. A pin rendered from a copy that drifted is how a green sweep and a correct-looking PDF end up
// describing different inputs, so the default source is the corpus and the header names it.
const corpusDir = path.join(here, '../../contracts/corpus/expected');
const caseDir = arg('cases', fs.existsSync(corpusDir) ? corpusDir : CASES);
const caseSet = caseDir === CASES ? 'web/cases' : 'contracts/corpus/expected';
const fit = arg('fit', 'none');
const target = Number(arg('target', '1'));
const W = workDir('re-pin');
const cases = fs.readdirSync(caseDir).filter(f => f.endsWith('.resolved.json')).map(f => f.replace('.resolved.json', '')).sort();
if (!looks.length || !cases.length) { console.error('re-pin: nothing to render'); process.exit(1); }
const sha = s => crypto.createHash('sha256').update(s).digest('hex');
const out = { template: templateHash, contracts: fs.readFileSync(path.join(here, '../../contracts/VERSION'), 'utf8').trim(),
  digest_script: 'engine-pdf/web/normalise-pdf.mjs (masks /CreationDate, /ModDate, /ID, xmp:CreateDate, xmp:ModifyDate, xmpMM:InstanceID, xmpMM:DocumentID; hashes every other byte)',
  cases, case_set: caseSet, fit, look_digest_construction: 'sha256 over the case names sorted, each as "<name>:<per-case digest>", concatenated with no separator and no trailing newline (utf8)', looks: {} };
for (const look of looks) {
  const per_case = {};
  for (const c of cases) {
    const r = JSON.parse(fs.readFileSync(`${caseDir}/${c}.resolved.json`, 'utf8')); r.templateId = look;
    const file = `${W}/${look}-${c}.pdf`;
    fs.writeFileSync(file, (await renderPdf(r, { fit, target })).pdf);
    per_case[c] = normaliseDigest(file);
  }
  const sorted = cases.slice().sort();
  out.looks[look] = { per_case, look_digest: sha(sorted.map(c => `${c}:${per_case[c]}`).join('')), cases: cases.length };
  console.log('pinned', look, cases.length, 'cases');
}
const compare = arg('compare', '');
if (compare) {
  const old = JSON.parse(fs.readFileSync(compare, 'utf8'));
  let same = 0, diff = 0, missing = 0;
  for (const [look, rec] of Object.entries(out.looks)) {
    const o = old.looks[look];
    if (!o) { missing++; console.log('NOT IN OLD PIN', look); continue; }
    for (const c of cases) {
      if (!(c in o.per_case)) { missing++; continue; }
      if (o.per_case[c] === rec.per_case[c]) same++; else { diff++; if (diff <= 5) console.log('DIGEST CHANGED', look, c, o.per_case[c].slice(0, 12), '->', rec.per_case[c].slice(0, 12)); }
    }
    console.log('look', look, 'look_digest', rec.look_digest === o.look_digest ? 'MATCHES the recorded value' : 'DIFFERS: ' + o.look_digest.slice(0, 12) + ' -> ' + rec.look_digest.slice(0, 12));
  }
  console.log(`compare: ${same} same, ${diff} changed, ${missing} not comparable`);
}
const write = arg('write', '');
if (write) { fs.writeFileSync(write, JSON.stringify(out, null, 1)); console.log('wrote', write); }
