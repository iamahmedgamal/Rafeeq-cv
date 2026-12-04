import fs from 'node:fs'; import crypto from 'node:crypto';
const lock = JSON.parse(fs.readFileSync('fonts.lock.json', 'utf8')); let bad = 0;
for (const f of lock.pdf.fonts) { const p = 'fonts-pdf/' + f.file; if (!fs.existsSync(p)) { console.error('missing', p); bad++; continue; }
  const h = crypto.createHash('sha256').update(fs.readFileSync(p)).digest('hex'); if (h !== f.sha256) { console.error('sha mismatch', f.file); bad++; } }
const ui = new Set(lock.ui.fonts.map(f => f.family)); for (const f of lock.pdf.fonts) if (ui.has(f.family)) { console.error('family in both sets:', f.family); bad++; }
if (bad) process.exit(1); console.log('FONTS LOCK OK (pdf ' + lock.pdf.fonts.length + ' files, ui ' + lock.ui.fonts.length + ' files, disjoint families)');
// Every family in the DOCUMENT stacks must resolve to a file in the pdf set (ui stacks are not checked here).
{ const tk = JSON.parse(fs.readFileSync('tokens.json', 'utf8')); const have = new Set(lock.pdf.fonts.map(f => f.family)); let b2 = 0;
  for (const [script, fams] of Object.entries(tk.font.stacks)) for (const fam of fams) if (!have.has(fam)) { console.error('doc stack', script, 'names', fam, 'which is not in the pdf font set'); b2++; }
  if (b2) process.exit(1); console.log('DOC FONT STACKS OK (' + Object.keys(tk.font.stacks).join(', ') + ' resolve to the pdf set)'); }
// Every listed locale must have a pdf font for its script.
{ const SCRIPT_FAMILY = { Arab: 'Noto Naskh Arabic', Latn: 'Noto Sans', Cyrl: 'Noto Sans', Grek: 'Noto Sans' };
  const have = new Set(JSON.parse(fs.readFileSync('fonts.lock.json', 'utf8')).pdf.fonts.map(f => f.family)); let b3 = 0;
  for (const x of JSON.parse(fs.readFileSync('locales.json', 'utf8')).locales) { const fam = SCRIPT_FAMILY[x.script];
    if (!fam || !have.has(fam)) { console.error('locale', x.code, 'script', x.script, 'has no font in the pdf set'); b3++; } }
  if (b3) process.exit(1); console.log('LOCALE FONTS OK (every locale script has a pdf font)'); }
