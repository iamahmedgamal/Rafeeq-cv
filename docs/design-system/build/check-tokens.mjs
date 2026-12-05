// check-tokens: (a) AA misses, (b) theme key parity, (c) doc.* referencing themed values, plus additive-only vs v1.0.0.
import { readFileSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
const here = dirname(fileURLToPath(import.meta.url)), design = resolve(here,'..','..'), root = resolve(design,'..');
const f = process.argv[2] || join(design,'system','out','tokens.v1.1.0.json');
const t = JSON.parse(readFileSync(f,'utf8')), v10 = JSON.parse(readFileSync(join(root,'contracts','tokens.json'),'utf8'));
const L = (h)=>{const c=[1,3,5].map(i=>parseInt(h.slice(i,i+2),16)/255).map(v=>v<=0.03928?v/12.92:((v+0.055)/1.055)**2.4);return .2126*c[0]+.7152*c[1]+.0722*c[2]};
const cr=(x,y)=>{const[p,q]=[L(x),L(y)].sort((m,n)=>n-m);return (p+.05)/(q+.05)};
let fail=0; const bad=(m)=>{fail++;console.log('FAIL',m)};
// (a)
let n=0; for (const th of ['light','dark']) for (const [fg,bg] of t.theme.pairs) { if(!t.theme[th][fg]||!t.theme[th][bg]){bad(`(a) ${th} missing ${!t.theme[th][fg]?fg:bg} needed for pair ${fg}/${bg}`);continue;} const v=cr(t.theme[th][fg],t.theme[th][bg]); n++; if (v<t.theme.minContrast) bad(`(a) AA ${th} ${fg} on ${bg} = ${v.toFixed(2)} < ${t.theme.minContrast}`); }
for (const [i,ac] of v10.color.accents.entries()) { n++; const v=cr(ac,'#FFFFFF'); if (v<4.5) bad(`(a) AA doc accent${i+1} on paper = ${v.toFixed(2)}`); }
for (const k of ['ink','muted']) { n++; const v=cr(t.color[k],t.doc.color.paper); if (v<4.5) bad(`(a) AA doc ${k} on paper ${v.toFixed(2)}`); }
console.log(`(a) ${n} contrast pairs checked`);
// (b)
const lk=Object.keys(t.theme.light).sort().join(), dk=Object.keys(t.theme.dark).sort().join();
if (lk!==dk) bad(`(b) theme key mismatch light=[${lk}] dark=[${dk}]`); else console.log(`(b) light/dark parity ok (${Object.keys(t.theme.light).length} keys)`);
for (const [fg,bg] of t.theme.pairs) for (const k of [fg,bg]) if(!(k in t.theme.light)) bad(`(b) pair uses unknown key ${k}`);
// (c)
let refs=0; const walk=(o,p)=>{ if(typeof o==='string'){ if(/\{(theme|ui|space|elevation|motion)\./.test(o)) bad(`(c) ${p} references themed/ui value: ${o}`); if(o.startsWith('{')) refs++; const hv=o.match(/^#[0-9A-Fa-f]{6}$/); if(hv && p!=='doc.color.paper'){ const th=[...Object.values(t.theme.light),...Object.values(t.theme.dark)].map(x=>x.toLowerCase()); if(th.includes(o.toLowerCase())) bad(`(c) ${p} literal equals a themed colour ${o}`);} } else if(o&&typeof o==='object') for(const [k,v] of Object.entries(o)) walk(v,p+'.'+k); };
walk(t.doc,'doc'); console.log(`(c) doc.* scanned, ${refs} references, none into theme/ui`);
// additive-only
const same=(a,b)=>JSON.stringify(a)===JSON.stringify(b);
for (const k of Object.keys(v10)) { if (k==='contractVersion') continue; if (k==='ui') { for (const kk of Object.keys(v10.ui)) if(!same(v10.ui[kk],t.ui[kk])) bad(`additive: ui.${kk} changed`); } else if(!same(v10[k],t[k])) bad(`additive: ${k} changed`); }
// frozen doc sizes
if(t.font.sizesPt.name!==22||t.font.sizesPt.body!==10.5||t.font.sizesPt.meta!==9.5) bad('frozen role sizes changed');
for (const sc of ['ar','latn']) for (const r of t.type.optical.roles) if (t.type.optical[sc][r].size!==1) bad(`type.optical.${sc}.${r}.size != 1`);
console.log(fail?`${fail} FAIL`:'CHECK-TOKENS PASS'); process.exit(fail?1:0);
