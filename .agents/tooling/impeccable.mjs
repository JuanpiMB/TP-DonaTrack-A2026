// Local-only launcher: no downloading, installing, permission changes or hooks.
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { createHash } from 'node:crypto';
import { spawnSync } from 'node:child_process';

const tooling = path.dirname(fileURLToPath(import.meta.url));
const agents = path.dirname(tooling);
const skill = path.join(agents, 'skills', 'impeccable');
const os = { win32: 'windows', darwin: 'darwin', linux: 'linux' }[process.platform];
const target = `${os}-${process.arch}`;
const asset = `impeccable-${target}${process.platform === 'win32' ? '.exe' : ''}`;
const binary = path.join(tooling, 'node_modules', '@impeccable', `cli-${target}`, 'bin', process.platform === 'win32' ? 'impeccable.exe' : 'impeccable');
const version = fs.readFileSync(path.join(skill, 'scripts', 'VERSION'), 'utf8').trim();
const row = fs.readFileSync(path.join(skill, 'scripts', 'engine-checksums.txt'), 'utf8').split(/\r?\n/).map(line => line.trim().split(/\s+/)).find(([v, a]) => v === version && a === asset);
if (!row || !fs.existsSync(binary)) {
  console.error('Motor local de Impeccable ausente o plataforma sin checksum. Restaurá .agents/tooling con npm ci --ignore-scripts; no se descargó ni ejecutó un motor alternativo.');
  process.exit(1);
}
const digest = createHash('sha256').update(fs.readFileSync(binary)).digest('hex');
if (digest !== row[2]) {
  console.error('SHA-256 del motor local de Impeccable inválido. Se rechaza la ejecución.');
  process.exit(1);
}
const result = spawnSync(binary, process.argv.slice(2), {
  stdio: 'inherit',
  shell: false,
  env: {
    ...process.env,
    DO_NOT_TRACK: '1',
    IMPECCABLE_HOME: path.join(agents, '.cache', 'impeccable'),
    IMPECCABLE_SKILL_DIR: skill,
    IMPECCABLE_SELF: `node "${fileURLToPath(import.meta.url)}"`
  }
});
if (result.error) {
  console.error(result.error.message);
  process.exit(1);
}
process.exit(result.status ?? 1);
