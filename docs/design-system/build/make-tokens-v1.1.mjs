// Builds the full contracts/tokens.json v1.1.0 candidate (additive over v1.0.0). Output: system/out/tokens.v1.1.0.json
import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
const here = dirname(fileURLToPath(import.meta.url)), design = resolve(here,'..','..'), root = resolve(design,'..');
const v10 = JSON.parse(readFileSync(join(root,'contracts','tokens.json'),'utf8'));
const a = JSON.parse(readFileSync(join(design,'system','proposals','tokens-additions.json'),'utf8')).additions;
const b = v10.ui.brand, d = a.ui.brandDark;
const v11 = structuredClone(v10); // the contract ships v1.1.0 itself: carry it verbatim
v11.changelogNote = '1.1.0 additive keys were proposed by lane G; since contract v1.0.25 they live in contracts/tokens.json and are read, not retyped.';
writeFileSync(join(design,'system','out','tokens.v1.1.0.json'), JSON.stringify(v11,null,1)+'\n');
console.log('wrote system/out/tokens.v1.1.0.json from the contract, version', v11.contractVersion, 'keys:', Object.keys(v11).join(','));
