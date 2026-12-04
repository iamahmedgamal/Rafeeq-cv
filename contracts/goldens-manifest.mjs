// Provenance for goldens. Usage: node goldens-manifest.mjs --write | (no args = verify)
import fs from 'node:fs'; import path from 'node:path'; import crypto from 'node:crypto';
const sha = p => crypto.createHash('sha256').update(fs.readFileSync(p)).digest('hex');
const list = (dir, re) => fs.existsSync(dir) ? fs.readdirSync(dir).filter(f => re.test(f)).sort().map(f => path.join(dir, f)) : [];
const files = [...list('corpus/expected', /\.json$/), ...list('parity-cases/expected', /\.json$/), ...list('parity-cases/cases', /\.json$/), ...list('corpus', /\.json$/)];
const inputs = { resolver: 'reference/resolve.mjs', catalogAr: 'i18n/ar.json', catalogEn: 'i18n/en.json', tokens: 'tokens.json', fontsLock: 'fonts.lock.json' };
const now = () => ({ version: process.env.CONTRACTS_VERSION || JSON.parse(fs.readFileSync('package.json','utf8')).version || 'unknown',
  templateSha12: process.env.TEMPLATE_SHA12 || (fs.existsSync('goldens.manifest.json') ? JSON.parse(fs.readFileSync('goldens.manifest.json','utf8')).templateSha12 : 'unset'),
  inputs: Object.fromEntries(Object.entries(inputs).map(([k, p]) => [k, sha(p)])), files: Object.fromEntries(files.map(f => [f, sha(f)])) });
if (process.argv[2] === '--write') { fs.writeFileSync('goldens.manifest.json', JSON.stringify(now(), null, 1) + '\n'); console.log('goldens manifest written, template', now().templateSha12); }
else {
  if (!fs.existsSync('goldens.manifest.json')) { console.error('goldens.manifest.json missing'); process.exit(1); }
  const m = JSON.parse(fs.readFileSync('goldens.manifest.json','utf8')), c = now(); let bad = 0;
  for (const k of Object.keys(c.inputs)) if (m.inputs[k] !== c.inputs[k]) { console.error('goldens built under a different', k); bad++; }
  for (const f of new Set([...Object.keys(m.files), ...Object.keys(c.files)])) if (m.files[f] !== c.files[f]) { console.error('golden changed or untracked:', f); bad++; }
  if (bad) { console.error('GOLDENS MANIFEST MISMATCH: regenerate goldens and run node goldens-manifest.mjs --write'); process.exit(1); }
  console.log('GOLDENS MANIFEST OK (template ' + m.templateSha12 + ', ' + Object.keys(m.files).length + ' files)');
}
