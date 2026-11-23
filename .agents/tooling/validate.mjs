// Read-only checks. Does not invoke vendor scripts, fetch URLs or write files.
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { createHash } from 'node:crypto';
import { execFileSync } from 'node:child_process';
import assert from 'node:assert/strict';
import { parse } from 'yaml';

const agents = path.dirname(path.dirname(fileURLToPath(import.meta.url)));
const repo = path.dirname(agents);
const root = path.join(agents, 'skills');
const expected = ['design-taste-frontend', 'donatrack-web-structure', 'impeccable', 'ui-ux-pro-max'];
const lock = JSON.parse(fs.readFileSync(path.join(agents, 'sources.lock.json'), 'utf8'));
const actualNames = fs.readdirSync(root, { withFileTypes: true }).filter(entry => entry.isDirectory()).map(entry => entry.name).sort();
assert.deepEqual(actualNames, expected, 'The installation must contain exactly the four requested skills.');

function filesUnder(directory) {
  const files = [];
  const visit = (current, prefix = '') => {
    for (const entry of fs.readdirSync(current, { withFileTypes: true })) {
      assert(!entry.isSymbolicLink(), `Unexpected symbolic link: ${current}/${entry.name}`);
      const relative = prefix + entry.name;
      if (entry.isDirectory()) visit(path.join(current, entry.name), relative + '/');
      else if (entry.isFile()) files.push(relative);
    }
  };
  visit(directory);
  return files.sort();
}

let count = 0;
for (const name of expected) {
  const directory = path.join(root, name);
  const text = fs.readFileSync(path.join(directory, 'SKILL.md'), 'utf8');
  const front = text.match(/^---\r?\n([\s\S]*?)\r?\n---(?:\r?\n|$)/);
  assert(front, `Missing YAML frontmatter: ${name}`);
  const data = parse(front[1]);
  assert.equal(data.name, name);
  assert.match(data.name, /^[a-z0-9]+(?:-[a-z0-9]+)*$/);
  assert(data.name.length <= 64);
  assert(typeof data.description === 'string' && data.description.trim().length > 0 && data.description.length <= 1024);
  assert(!data.hooks, `Executable frontmatter hooks are forbidden: ${name}`);
  assert(!text.includes('[TODO:'), `Unfinished skill: ${name}`);
  const record = lock.skills.find(item => item.name === name);
  assert(record, `Missing provenance: ${name}`);
  const actualFiles = filesUnder(directory);
  assert.deepEqual(actualFiles, Object.keys(record.installedFiles).sort(), `Missing or unexpected resource in ${name}`);
  for (const file of actualFiles) {
    const digest = createHash('sha256').update(fs.readFileSync(path.join(directory, file))).digest('hex');
    assert.equal(digest, record.installedFiles[file], `Resource changed: ${name}/${file}`);
    count++;
  }
  const changed = Object.keys(record.upstreamFiles ?? {}).filter(file => record.upstreamFiles[file] !== record.installedFiles[file]).sort();
  const allowed = name === 'impeccable' ? ['SKILL.md', 'scripts/impeccable', 'scripts/impeccable.cmd'] : name === 'donatrack-web-structure' ? [] : ['SKILL.md'];
  assert.deepEqual(changed, allowed, `Unexpected local adaptation: ${name}`);
  for (const match of text.matchAll(/\[[^\]]*\]\(([^)]+)\)/g)) {
    const link = match[1].split('#')[0];
    if (!link || /^[a-z]+:|^\/|^<|\s/.test(link)) continue;
    assert(fs.existsSync(path.resolve(directory, link)), `Broken SKILL.md reference: ${name}/${link}`);
  }
  console.log(`PASS ${name}: frontmatter, ${actualFiles.length} files, references and SHA-256; documented adaptations only.`);
}

for (const relative of [
  'ui-ux-pro-max/scripts/search.py', 'ui-ux-pro-max/scripts/core.py',
  'ui-ux-pro-max/data/ux-guidelines.csv', 'design-taste-frontend/scripts/start.mjs',
  'design-taste-frontend/scripts/consistency.mjs', 'design-taste-frontend/library/palettes.json',
  'design-taste-frontend/library/type.json', 'design-taste-frontend/assets/photos/photos.json',
  'impeccable/reference/audit.md', 'impeccable/reference/polish.md',
  'impeccable/scripts/VERSION', 'impeccable/scripts/engine-checksums.txt',
  'donatrack-web-structure/references/frontend-map.md'
]) assert(fs.existsSync(path.join(root, relative)), `Required resource absent: ${relative}`);

for (const relative of ['.codex/hooks.json', '.codex/config.toml', '.agents/hooks.json', '.claude/settings.json', '.taste-skill']) {
  assert(!fs.existsSync(path.join(repo, relative)), `Unexpected automatic hook/state/permission configuration: ${relative}`);
}
const toolingPackage = JSON.parse(fs.readFileSync(path.join(agents, 'tooling', 'package.json'), 'utf8'));
const toolingLock = JSON.parse(fs.readFileSync(path.join(agents, 'tooling', 'package-lock.json'), 'utf8'));
for (const [name, version] of Object.entries(toolingPackage.devDependencies)) {
  assert(/^\d+\.\d+\.\d+$/.test(version), `Unpinned tool: ${name}`);
  assert.equal(toolingLock.packages['node_modules/' + name].version, version);
  assert.equal(JSON.parse(fs.readFileSync(path.join(agents, 'tooling', 'node_modules', name, 'package.json'), 'utf8')).version, version);
}
const os = { win32: 'windows', darwin: 'darwin', linux: 'linux' }[process.platform];
const engine = path.join(agents, 'tooling', 'node_modules', '@impeccable', `cli-${os}-${process.arch}`, 'bin', process.platform === 'win32' ? 'impeccable.exe' : 'impeccable');
const asset = `impeccable-${os}-${process.arch}${process.platform === 'win32' ? '.exe' : ''}`;
const version = fs.readFileSync(path.join(root, 'impeccable', 'scripts', 'VERSION'), 'utf8').trim();
const expectedHash = fs.readFileSync(path.join(root, 'impeccable', 'scripts', 'engine-checksums.txt'), 'utf8').split(/\r?\n/).map(line => line.trim().split(/\s+/)).find(([v, a]) => v === version && a === asset)?.[2];
assert(expectedHash, 'Engine asset absent from the pinned upstream checksum manifest.');
assert.equal(createHash('sha256').update(fs.readFileSync(engine)).digest('hex'), expectedHash, 'Engine checksum mismatch.');
const diff = execFileSync('git', ['diff', '--name-only', 'develop', '--'], { cwd: repo, encoding: 'utf8' }).trim();
assert.equal(diff, '', 'Tracked DonaTrack files differ from develop.');
console.log(`PASS: ${count} skill files; pinned local tooling and engine; no hooks, permission changes or modifications to tracked application files.`);
