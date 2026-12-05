// A private work directory per gate process.
//
// Why: the gates used to write fixed paths under /tmp (/tmp/hc.pdf, /tmp/cc.pdf, and so on). Two gate runs at once then
// read each other's PDFs, which produces crashes and, worse, plausible numbers from someone else's render: a parallel run
// of three templates reported "13 split headers" from renders its neighbour had overwritten. A gate must report the tree
// it was pointed at, never whatever else happened to be writing at the time. Every gate takes its scratch directory from
// here, and the directory is removed when the process exits.
//
// A gate killed with SIGKILL (the kernel's OOM killer, exit 137, is how a heavy sweep dies on a small box) cannot run its
// exit handler, so its directory survives. Each run therefore sweeps siblings of its own gate tag whose process is gone
// and which are over an hour old. A live process's directory is never touched, and the age floor means a pid that has
// since been reused cannot cost another gate its scratch space.
import fs from 'node:fs'; import os from 'node:os'; import path from 'node:path';

const STALE_MS = 60 * 60 * 1000;

function sweepStale(parent, tag) {
  let names;
  try { names = fs.readdirSync(parent); } catch { return; }
  const prefix = tag + '-';
  for (const name of names) {
    if (!name.startsWith(prefix)) continue;
    const pid = Number(name.slice(prefix.length).split('-')[0]);
    if (!Number.isInteger(pid) || pid <= 0) continue;
    let alive = false;
    try { process.kill(pid, 0); alive = true; } catch (e) { alive = e.code === 'EPERM'; }
    if (alive) continue;
    const full = path.join(parent, name);
    try {
      if (Date.now() - fs.statSync(full).mtimeMs < STALE_MS) continue;
      fs.rmSync(full, { recursive: true, force: true });
    } catch { /* another process may be sweeping the same directory */ }
  }
}

export function workDir(tag = 'gate') {
  const parent = os.tmpdir();
  sweepStale(parent, tag);
  const dir = fs.mkdtempSync(path.join(parent, `${tag}-${process.pid}-`));
  if (process.env.GATE_DEBUG) console.error('[workdir]', dir);
  const clean = () => { try { fs.rmSync(dir, { recursive: true, force: true }); } catch { /* nothing to clean */ } };
  process.on('exit', clean);
  process.on('SIGINT', () => { clean(); process.exit(130); });
  process.on('SIGTERM', () => { clean(); process.exit(143); });
  return dir;
}
