// The render projection: combining marks (harakat) are dropped before typesetting.
//
// Why: the compiler draws a base+mark cluster as two glyphs, a zero-width mark glyph and the base, and each of them
// carries the cluster's text (the mark glyph's ToUnicode and the base glyph's /ActualText both say "base+mark"). Every
// extractor we tested then returns the word broken and duplicated: pdftotext gives "حسا ًبًبا" for "حسابًا", mutool
// gives "حساًبًًبا". The mark glyph sits at its own position, so the word splits there, and a reader that honours
// /ActualText emits the cluster a second time.
//
// Six repairs were measured on the delivered PDF before falling back to this projection: the mark glyph mapped to the
// mark alone, to the base alone, deleted; /ActualText rewritten to the base; /ActualText removed; the mark glyph wrapped
// as an /Artifact. Each left either a duplicated letter or a missing one ("حسا ببا", "جيد د"), and none produced the
// golden line. So the fix cannot be a ToUnicode rewrite of this compiler's output.
//
// The model is NOT touched: the editor, the JSON Resume export and the app's own data keep every mark the user typed.
// Only the typeset page and its text layer carry the unmarked form, and the export screen says so.
//
// Consequence for the contracts: `corpus/expected/*.lines.json` holds the unmarked form for any line that carries a
// mark, because it states what the PDF text layer holds.
const MARKS = /[\u064B-\u065F\u0670]/g;

export function stripMarks(text) {
  return typeof text === 'string' ? text.replace(MARKS, '') : text;
}

function walk(o) {
  if (typeof o === 'string') return stripMarks(o);
  if (Array.isArray(o)) return o.map(walk);
  if (o && typeof o === 'object') {
    const out = {};
    for (const [k, v] of Object.entries(o)) out[k] = walk(v);
    return out;
  }
  return o;
}

// Returns a projected copy. MARK_PROJECTION=0 renders the unprojected model: that switch exists so a gate can prove it
// still fails on a marked case, not as a user option.
export function projectForRender(resolved) {
  if (process.env.MARK_PROJECTION === '0') return resolved;
  return walk(resolved);
}

export function hasMarks(text) {
  MARKS.lastIndex = 0;
  return typeof text === 'string' && MARKS.test(text);
}

// Every text string in a resolved CV that carries a mark, for the gate's denominator.
export function markedStrings(resolved) {
  const out = [];
  const walkStr = o => {
    if (typeof o === 'string') { if (hasMarks(o)) out.push(o); }
    else if (Array.isArray(o)) o.forEach(walkStr);
    else if (o && typeof o === 'object') Object.values(o).forEach(walkStr);
  };
  walkStr([resolved.header, resolved.sections]);
  return out;
}
