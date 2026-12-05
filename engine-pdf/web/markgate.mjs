// The text layer of a marked CV must carry the unmarked word, whole, and no mark at all.
//
// Why: the compiler draws a base+mark cluster as two glyphs (a zero-width mark glyph and the base), each carrying the
// cluster's text. Every extractor we tested returns the word broken at the mark ("حسا ًبًبا" in pdftotext, "حساًبًًبا"
// in mutool), so an importer, an ATS or a search box cannot find "حسابًا" in the file. The renderer therefore drops
// combining marks in the projection (web/project.mjs) and the model keeps them; this gate holds that contract on the
// delivered PDF: no mark in the text layer, and every marked word present as one unbroken token.
//
// What it fails on: any harakat in the extracted text, or a marked word that does not appear whole once whitespace is
// ignored (which is exactly how the broken-cluster defect shows up). It exits 77 when no case carries a mark, so a
// corpus that lost its marked cases cannot pass by examining nothing.
//
// Prove it can fail: MARK_PROJECTION=0 TPLS=clean-1 node markgate.mjs
import fs from 'node:fs'; import { execFileSync } from 'node:child_process'; import { renderPdf } from './engine.mjs';
import { CASES, requireCases } from './cases.mjs';
import { workDir } from './workdir.mjs';
import { markedStrings } from './project.mjs';
const W = workDir('markgate');
requireCases();
const MARKS = /[\u064B-\u065F\u0670]/;
const stripMarks = s => s.replace(new RegExp(MARKS.source, 'g'), '');
const BIDI = /[\u200e\u200f\u202a-\u202e\u2066-\u2069]/g;
let n = 0, bad = 0, marked = 0, tokens = 0;
for (const f of fs.readdirSync(CASES).filter(x => x.endsWith('.resolved.json'))) for (const t of (process.env.TPLS ? process.env.TPLS.split(',') : ['clean-1', 'classic-1', 'compact-1'])) {
  const r = JSON.parse(fs.readFileSync(CASES + '/' + f, 'utf8')); r.templateId = t;
  const strings = markedStrings(r);
  if (!strings.length) continue;
  marked++;
  fs.writeFileSync(`${W}/mg.pdf`, (await renderPdf(r)).pdf); n++;
  const raw = execFileSync('pdftotext', [`${W}/mg.pdf`, '-'], { encoding: 'utf8' }).replace(BIDI, '');
  const left = raw.match(new RegExp(MARKS.source, 'g'));
  if (left) { bad++; console.error('MARKS IN TEXT LAYER', f, t, left.length, 'marks; first line:', JSON.stringify(raw.split('\n').find(l => MARKS.test(l)) || '')); }
  const flat = raw.replace(/\s+/g, '');
  for (const s of strings) for (const word of stripMarks(s).split(/\s+/).filter(w => w.length > 1)) {
    tokens++;
    if (!flat.includes(word)) { bad++; if (bad < 12) console.error('WORD BROKEN', f, t, JSON.stringify(word), 'from', JSON.stringify(s)); }
  }
}
if (!marked) { console.error('MARK GATE SKIPPED (no case in ' + CASES + ' carries a combining mark: nothing examined)'); process.exit(77); }
if (!n) { console.error('no renders'); process.exit(1); }
if (bad) { console.error(bad + ' mark problems in ' + n + ' renders (' + marked + ' marked case/look pairs, ' + tokens + ' words)'); process.exit(1); }
console.log('MARKS OK (' + n + ' renders of marked cases, ' + tokens + ' marked words whole in the text layer, no marks left)');
