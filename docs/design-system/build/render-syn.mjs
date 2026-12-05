import fs from 'node:fs';
const [root, casePath, out] = process.argv.slice(2);
const { renderPdf } = await import(`${root}/web/engine.mjs`);
const r = JSON.parse(fs.readFileSync(casePath,'utf8'));
const o = await renderPdf(r, { fit:'none' });
fs.writeFileSync(out, o.pdf);
