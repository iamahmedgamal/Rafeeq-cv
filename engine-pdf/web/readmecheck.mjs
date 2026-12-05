// Keeps the engine README header honest. Usage: node readmecheck.mjs --write | (no args = verify)
//
// The header is the only statement about THIS build; older sections below it are the record of sweeps done at
// earlier templates and must not be read as current. A lane that trusts a stale header measures the wrong
// template, so the header is generated from the two files that actually define the build:
//   web/template.typ.sha256  (the template hash)
//   CONTRACTS_VERSION        (the contracts version this tree was cut against)
// --write regenerates the three header lines; the default mode verifies and fails on any drift.
import fs from 'node:fs'; import path from 'node:path';
const root = path.resolve(path.dirname(new URL(import.meta.url).pathname), '..'); // engine-pdf/
const readme = path.join(root, 'README.md');
const shaFile = path.join(root, 'web', 'template.typ.sha256');
const cvFile = path.join(root, 'CONTRACTS_VERSION');
let bad = 0;
if (!fs.existsSync(shaFile)) { console.error('missing web/template.typ.sha256; run node lock.mjs in web/'); bad++; }
if (!fs.existsSync(cvFile)) { console.error('missing CONTRACTS_VERSION; the build must write the contracts version it was cut against'); bad++; }
if (bad) process.exit(1);
const sha = fs.readFileSync(shaFile, 'utf8').trim().split(/\s+/)[0];
const cv = fs.readFileSync(cvFile, 'utf8').trim();
const title = `# Engine build: contracts ${cv} / template ${sha.slice(0, 12)}`;
const block = [title,
  `Template: engine-pdf/web/template.typ`,
  `Hash:     ${sha} (see web/template.typ.sha256)`,
  `Contracts: ${cv} (see CONTRACTS_VERSION)`,
  ``,
  `This header is the only statement about this build and readmecheck.mjs enforces it against template.typ.sha256`,
  `and CONTRACTS_VERSION. Sections below that name an older template or contracts version are the record of the`,
  `sweep done at that build, not a description of this one.`].join('\n');
if (process.argv[2] === '--write') {
  const cur = fs.existsSync(readme) ? fs.readFileSync(readme, 'utf8') : '';
  const lines = cur.split('\n');
  const at = lines.findIndex(l => l.startsWith('## ')); // everything from the first section heading down is body
  const body = at >= 0 ? lines.slice(at).join('\n') : '';
  fs.writeFileSync(readme, block + '\n' + (body ? '\n' + body.replace(/^\n+/, '') + '\n' : ''));
  console.log(`README header written: contracts ${cv}, template ${sha.slice(0, 12)}`);
} else {
  const cur = fs.readFileSync(readme, 'utf8').split('\n');
  const want = block.split('\n');
  for (let i = 0; i < want.length - 2; i++) if (cur[i] !== want[i]) { console.error(`README header line ${i + 1} is stale:\n  has:  ${cur[i]}\n  want: ${want[i]}`); bad++; }
  if (bad) { console.error('ENGINE README HEADER STALE: run node web/readmecheck.mjs --write before building the tarball'); process.exit(1); }
  console.log(`README header OK (contracts ${cv}, template ${sha.slice(0, 12)})`);
}
