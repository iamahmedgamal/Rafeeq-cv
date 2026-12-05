// Generates REVIEW-ar.md from the contract and the data folder: one pass for a human Arabic reader.
// Every Arabic string is read, never retyped. Run: node system/build/review-ar.mjs
import { readFileSync, writeFileSync, existsSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
const here = dirname(fileURLToPath(import.meta.url)), design = resolve(here, '..', '..'), root = resolve(design, '..');
const J = (p) => JSON.parse(readFileSync(p, 'utf8'));
const ar = J(join(root, 'contracts', 'i18n', 'ui.ar.json')), en = J(join(root, 'contracts', 'i18n', 'ui.en.json'));
const tokens = J(join(root, 'contracts', 'tokens.json'));
const ui = Object.keys(ar).filter((k) => k.startsWith('ui.')).sort();
const other = Object.keys(ar).filter((k) => !k.startsWith('ui.')).sort();
const row = (k) => `| \`${k}\` | ${ar[k]} | ${en[k] ?? ''} |`;
const out = [];
out.push('# Arabic review list (lane G)', '',
  `Generated from contracts/tokens.json ${tokens.contractVersion} and i18n/ui.ar.json + ui.en.json. Nothing here is machine reviewed: this is the Arabic a human reader should check, in the order it lives in the contract.`, '',
  'The data folder (weak-phrases.json, sentence-builder.json) is lane F2\'s and is not shipped inside the contracts bundle, so its Arabic is not listed here; when it arrives at contracts/data this generator picks it up and lists every entry with its id.', '',
  `## 1. UI strings (${ui.length} keys, ui.* prefix)`, '', '| key | Arabic | English meaning |', '| --- | --- | --- |', ...ui.map(row), '');
if (other.length) out.push(`## 2. Other contract strings (${other.length} keys)`, '', '| key | Arabic | English meaning |', '| --- | --- | --- |', ...other.map(row), '');
const dataDir = join(root, 'contracts', 'data');
const files = existsSync(dataDir) ? ['weak-phrases.json', 'sentence-builder.json'].filter((f) => existsSync(join(dataDir, f))) : [];
if (files.length) {
  out.push('## 3. Arabic from the data folder (reviewed:false until a human says otherwise)', '');
  for (const f of files) {
    const d = J(join(dataDir, f)); const rows = [];
    const walk = (o, id) => {
      if (Array.isArray(o)) return o.forEach((v) => walk(v, id));
      if (o && typeof o === 'object') {
        const label = o.ar ?? o.arabic ?? '';
        if (label) rows.push(`| ${f} | \`${o.id ?? o.key ?? id ?? ''}\` | ${label} | ${o.en ?? o.english ?? ''} |`);
        for (const [k, v] of Object.entries(o)) if (v && typeof v === 'object') walk(v, o.id ?? o.key ?? k);
      }
    };
    walk(d, '');
    out.push(`### ${f} (${rows.length} entries)`, '', '| file | id | Arabic | English |', '| --- | --- | --- | --- |', ...rows, '');
  }
}
const dest = process.argv[2] ? resolve(process.argv[2]) : join(design, 'REVIEW-ar.md');
writeFileSync(dest, out.join('\n'));
console.log(`review-ar.mjs: ${ui.length} ui keys + ${other.length} other, ${files.length} data files`);
