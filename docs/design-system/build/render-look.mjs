import fs from 'node:fs';
const [look, caseName, out] = process.argv.slice(2);
const { renderPdf } = await import('/downloads/eng-fa16/engine-pdf/web/engine.mjs');
const r = JSON.parse(fs.readFileSync(`/downloads/eng-fa16/contracts/corpus/expected/${caseName}.resolved.json`,'utf8'));
r.templateId = look;
const o = await renderPdf(r, { fit:'none' });
fs.writeFileSync(out, o.pdf);
console.log('ok', look, o.pageCount);
