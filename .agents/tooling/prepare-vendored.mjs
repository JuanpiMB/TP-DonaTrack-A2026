// Explicit installation only. Never runs vendor code or overwrites a skill.
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { createHash } from 'node:crypto';
import { parse, stringify } from 'yaml';

const agents = path.dirname(path.dirname(fileURLToPath(import.meta.url)));
const stage = process.argv[2];
if (!stage || !fs.statSync(stage).isDirectory()) throw new Error('Provide the reviewed staging directory containing the three external skills.');
const names = ['ui-ux-pro-max', 'design-taste-frontend', 'impeccable'];
const lockPath = path.join(agents, 'sources.lock.json');
if (fs.existsSync(lockPath)) throw new Error('sources.lock.json already exists; review the existing installation instead of overwriting it.');
for (const name of names) {
  if (fs.existsSync(path.join(agents, 'skills', name))) throw new Error(`Existing skill: ${name}`);
  if (!fs.existsSync(path.join(stage, name, 'SKILL.md'))) throw new Error(`Missing staged SKILL.md: ${name}`);
}

function inventory(dir) {
  const files = {};
  function visit(current, prefix = '') {
    for (const entry of fs.readdirSync(current, { withFileTypes: true }).sort((a, b) => a.name.localeCompare(b.name, 'en'))) {
      const relative = prefix + entry.name;
      const absolute = path.join(current, entry.name);
      if (entry.isSymbolicLink()) throw new Error(`Unexpected symlink: ${absolute}`);
      if (entry.isDirectory()) visit(absolute, relative + '/');
      else if (entry.isFile()) files[relative] = createHash('sha256').update(fs.readFileSync(absolute)).digest('hex');
      else throw new Error(`Unsupported entry: ${absolute}`);
    }
  }
  visit(dir);
  return files;
}

const notes = {
  'ui-ux-pro-max': `## DonaTrack integration (local adaptation)\n\nRead the repository AGENTS.md before applying search results. This project is\nSpring MVC + Thymeleaf SSR with existing CSS tokens and vanilla JavaScript.\nDo not install Tailwind, React, Next.js, GSAP or another runtime from a search\nrecommendation. Prefer domain searches (ux, web, color, typography, chart) and\ntranslate their advice to the existing stack. Existing identity and task scope\ntake priority over generated palettes and defaults.\n\nOn Windows run Python commands through\n\`& ./.agents/tooling/python.ps1 .agents/skills/ui-ux-pro-max/scripts/search.py\`.\nThis resolver uses an existing Python without installing anything. Search and\nnon-persistent design-system output are read-only; --persist and --force write\nfiles and are not installation checks.\n\n`,
  'design-taste-frontend': `## DonaTrack integration (local adaptation)\n\nApply repository AGENTS.md first. This skill refines visual judgment within\nDonaTrack's existing Thymeleaf SSR, CSS tokens, role flows and WCAG AA goals.\nIts marketing-site rules are suggestions, not requirements for dashboards,\nforms, operational screens, real addresses or other domain data. Preserve\nuseful captions, existing copy, brand assets and accessible reduced motion.\nDo not impose full-screen sections, new fonts, effects or a framework.\n\nThe upstream Stop hook was removed from this file. No hook is registered.\nDo not run dealers, gate --start or finish gates automatically: they write\nstate. Some browser-check scripts pass Chromium --no-sandbox; use the normal\nconnected browser instead unless a future, separately reviewed task permits\nan appropriate check. References and assets remain available as design\nresources; do not copy the starter or kit into the application automatically.\n\n`,
  impeccable: `## DonaTrack integration (local adaptation)\n\nFollow repository AGENTS.md and the requested scope. DonaTrack uses Spring MVC,\nThymeleaf SSR and existing CSS; use Operate for application screens. An audit\nreports findings and does not authorize fixes, a new design system, new product\nfiles, changes to business logic or deployment, or automatic hook repair.\n\nNo hooks or approval/sandbox settings were installed. Do not enable hooks,\nrun repair/init/pin/world/live flows, create accounts or install global tools\nas a side effect of design work. Read-only reviews can use the references\ndirectly when the engine would require unapproved writes or network access.\n\nThe launchers here are local-only adapters. They call\n\`node .agents/tooling/impeccable.mjs\`, verify the pinned local engine SHA-256,\nand disable telemetry. They never download binaries or use a global cache.\nMissing engine: restore the reviewed tooling dependencies with npm ci\n--ignore-scripts; do not fall back to a global install or external download.\n\n`
};

const records = [];
for (const name of names) {
  const source = path.join(stage, name);
  const destination = path.join(agents, 'skills', name);
  const upstreamFiles = inventory(source);
  fs.cpSync(source, destination, { recursive: true, errorOnExist: true, force: false });
  const skillFile = path.join(destination, 'SKILL.md');
  const original = fs.readFileSync(skillFile, 'utf8').replace(/\r\n/g, '\n');
  const front = original.match(/^---\n([\s\S]*?)\n---\n/);
  if (!front) throw new Error(`Invalid staged frontmatter: ${name}`);
  const data = parse(front[1]);
  if (name === 'design-taste-frontend') delete data.hooks;
  let body = original.slice(front[0].length);
  body = body.replace('These nine win over everything else in this skill.', 'These are upstream marketing-site defaults. Apply them only where consistent with DonaTrack requirements and the requested surface.');
  body = body.replace('This skill gives you the tools and permission to make design', 'This skill supplies design guidance within the user-authorized scope to make design');
  fs.writeFileSync(skillFile, `---\n${stringify(data).trimEnd()}\n---\n\n${notes[name]}${body}`, 'utf8');
  if (name === 'impeccable') {
    fs.writeFileSync(path.join(destination, 'scripts', 'impeccable.cmd'), '@echo off\r\nrem DonaTrack adapter: local engine only, no automatic downloads or hooks.\r\nnode "%~dp0..\\..\\..\\tooling\\impeccable.mjs" %*\r\nexit /b %errorlevel%\r\n');
    fs.writeFileSync(path.join(destination, 'scripts', 'impeccable'), '#!/bin/sh\n# DonaTrack adapter: local engine only, no downloads or hooks.\nscript_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd) || exit 1\nexec node "$script_dir/../../../tooling/impeccable.mjs" "$@"\n');
  }
  records.push({ name, upstreamFiles, installedFiles: inventory(destination) });
}

records.push({ name: 'donatrack-web-structure', installedFiles: inventory(path.join(agents, 'skills', 'donatrack-web-structure')) });
const sources = {
  'ui-ux-pro-max': { repository: 'https://github.com/nextlevelbuilder/ui-ux-pro-max-skill', package: 'ui-ux-pro-max-cli', version: '2.15.0', integrity: 'sha512-D0J/C40xrzzi5si6ZLtRGbEE5v3QjL7d4wJNnasmP3yfDSrGiuqVCdwQiqCNnIkbqOuVoA/uonR2o1WKXh3urw==', method: 'Official uipro init --ai codex in staging; only the requested ui-ux-pro-max skill copied.', licenseCommit: '6ec2bb58334ca3014573c4cbd4834ee3a40afd9d', adaptations: ['DonaTrack integration section and normalized frontmatter; data and Python code unchanged.'] },
  'design-taste-frontend': { repository: 'https://github.com/Leonxlnx/taste-skill', commit: 'f6b76575f949707b4e3c37cd86cb44b0b98643e8', sourcePath: 'skills/taste-skill', version: '2.5.1', installer: 'skills@1.9.0', method: 'Official skills add pinned tree URL --skill design-taste-frontend --agent codex --copy --yes in staging; telemetry disabled.', adaptations: ['Removed Stop hook from SKILL.md frontmatter.', 'DonaTrack integration section and precedence clarification; all scripts, references and assets unchanged.'] },
  impeccable: { repository: 'https://github.com/pbakaus/impeccable', commit: 'b49177d32788f2dc585c42831d845dacf1ebed2c', sourcePath: '.agents/skills/impeccable', version: '4.10.0', engineVersion: '0.1.27', method: 'Documented manual-copy method; OpenAI skill-installer with --dest and sparse Git checkout at the pinned commit. Only the skill subtree and LICENSE copied; no provider hooks.', adaptations: ['DonaTrack integration section and user-authorization clarification.', 'Replaced Unix and Windows launchers with local-only adapters; npm engine hash verified against upstream manifest.'] },
  'donatrack-web-structure': { version: '1.0.0', origin: 'Authored for DonaTrack from the user requirements and the existing frontend.', frontendBaseCommit: '86623284694e4cc7ed808c6a002afdd51738df83', method: 'Instruction-only local skill; no dependency on claude-quickstarts.' }
};
fs.writeFileSync(lockPath, JSON.stringify({ schemaVersion: 1, installedOn: '2026-11-22', hashAlgorithm: 'sha256', skills: records.map(record => ({ ...sources[record.name], ...record })) }, null, 2) + '\n', { flag: 'wx' });
console.log('Installed exactly three external skills beside the DonaTrack skill. Hooks disabled; sources and file hashes recorded.');
