# Skills UX/UI de DonaTrack

Instaladas el 22 de noviembre de 2026 en
`C:\Users\Joaquin\A-Personal\UTN\DonaTrack`, rama local `chore/ux-skills`,
creada desde `develop` (`86623284694e4cc7ed808c6a002afdd51738df83`).
No se rediseñó ninguna interfaz ni se modificaron archivos de la aplicación.

## Skills y versiones

Todas las rutas de esta tabla son relativas a la carpeta local indicada arriba.

| Skill / entrada | Versión u origen fijado | Responsabilidad |
| --- | --- | --- |
| [donatrack-web-structure](skills/donatrack-web-structure/SKILL.md) | Propia, `1.0.0`; basada en el frontend del commit `8662328` | Arquitectura de información, navegación y jerarquía |
| [ui-ux-pro-max](skills/ui-ux-pro-max/SKILL.md) | Paquete oficial `ui-ux-pro-max-cli@2.15.0` | Sistema de diseño y patrones UX |
| [design-taste-frontend](skills/design-taste-frontend/SKILL.md) | Taste `2.5.1`, commit `f6b76575f949707b4e3c37cd86cb44b0b98643e8` | Criterio visual y refinamiento |
| [impeccable](skills/impeccable/SKILL.md) | `4.10.0`, commit `b49177d32788f2dc585c42831d845dacf1ebed2c`; motor `0.1.27` | Auditoría, evaluación y pulido autorizado |

Ubicaciones completas: `.agents\skills\<nombre-de-la-skill>\SKILL.md`
dentro de `C:\Users\Joaquin\A-Personal\UTN\DonaTrack`.

Procedencia, métodos de instalación, integridad npm, adaptaciones y hashes
SHA-256 de todos los archivos: [sources.lock.json](sources.lock.json).
Cada skill externa incluye la licencia de su repositorio. Las skills ocupan
aproximadamente 40,7 MiB en conjunto; Taste aporta 35 MiB de recursos propios.
Se copiaron sólo las carpetas de skills necesarias, no repositorios completos.

Fuentes:

- [UI UX Pro Max](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill):
  se ejecutó el CLI oficial `uipro init --ai codex` en staging. El paquete
  también genera seis skills adicionales; se copió únicamente `ui-ux-pro-max`.
  La versión npm y su integridad son la referencia del contenido instalado;
  no se atribuye ese paquete a un commit de GitHub que npm no declara.
- [Taste, commit fijado](https://github.com/Leonxlnx/taste-skill/tree/f6b76575f949707b4e3c37cd86cb44b0b98643e8/skills/taste-skill):
  instalador oficial `skills@1.9.0`, limitado con `--skill design-taste-frontend
  --agent codex --copy --yes`, sobre la URL del árbol fijado. Se ejecutó en
  staging, con telemetría deshabilitada, y se revisó antes de copiarlo aquí.
- [Impeccable, commit fijado](https://github.com/pbakaus/impeccable/tree/b49177d32788f2dc585c42831d845dacf1ebed2c/.agents/skills/impeccable):
  método oficial de copia manual de `.agents/skills/impeccable`. Se usó el
  helper de `skill-installer` de OpenAI, con `--dest`, `--method git` y el commit
  fijado, para descargar sólo ese subárbol mediante sparse checkout.
  Se revisó el instalador de Impeccable: admite `--no-hooks`, pero se prefirió
  la copia fijada para no registrar hooks ni instalar agentes adicionales.
- `anthropics/claude-quickstarts` no se instaló ni se copió: la skill de
  estructura se escribió a partir de los requisitos y la arquitectura real.

## Uso en VS Code y Codex

Abrir la carpeta DonaTrack en VS Code e iniciar una nueva sesión de Codex
con ese directorio de trabajo. Invocar una skill por su nombre con `$`:

```text
$donatrack-web-structure Planificá la navegación del panel de entidades y sus
formularios, hasta tres niveles; respetá las rutas existentes. No edites archivos.

$ui-ux-pro-max Revisá los patrones UX para errores y estados vacíos de los
formularios Thymeleaf; proponé ajustes sobre los tokens actuales, sin implementarlos.

$design-taste-frontend Evaluá la jerarquía visual del dashboard de donantes
con la identidad actual. Presentá sugerencias; no cambies el framework ni el código.

$impeccable audit Revisá accesibilidad, responsive y consistencia del frontend
existente. Entregá hallazgos con ubicación y prioridad, sin corregir archivos.
```

Para un trabajo completo, el orden es estructura → patrones/sistema de diseño
→ refinamiento visual → auditoría y pulido. Para una tarea pequeña, usar sólo
las pertinentes. `AGENTS.md` contiene la precedencia y las restricciones del
proyecto: MVC/SSR, Thymeleaf, APIs REST, CSS propio, roles, tres niveles de
navegación, responsive y WCAG AA prevalecen sobre recomendaciones externas.

La documentación oficial reconoce [`.agents/skills` como ubicación de
skills locales](https://learn.chatgpt.com/docs/build-skills#where-codex-loads-local-skills).
La validación de archivos y el listado del instalador **no prueban** que el
selector de la sesión actual de Codex ya las haya cargado. Codex puede detectar
cambios automáticamente; si no aparecen en una sesión nueva desde esta carpeta,
reiniciar Codex o recargar la ventana de VS Code y comprobar de nuevo.

## Dependencias locales

Herramientas separadas del sistema DonaTrack en `tooling/`:

- Node `24.22.1`, npm `11.19.1`: disponibles; satisfacen los requisitos.
- `ui-ux-pro-max-cli@2.15.0`, `skills@1.9.0`, `impeccable@4.10.0` y
  `yaml@2.9.1`: fijados en `tooling/package.json` y `package-lock.json`.
- El paquete opcional `@impeccable/cli-windows-x64@0.1.27` está instalado
  localmente. El launcher verifica su SHA-256 contra el manifiesto upstream
  antes de ejecutarlo; no descarga binarios ni busca instalaciones globales.
- Python `3.12.14`: disponible dentro del runtime de Codex, aunque los alias
  `python`/`python3` del PATH apuntan a Microsoft Store. `tooling/python.ps1`
  resuelve un Python existente o el del runtime sin modificar el sistema.
  Puede indicarse otro ejecutable existente con `DONATRACK_PYTHON`.
- Chrome y Edge están instalados. `ffmpeg` no está disponible en el PATH; es
  opcional para ciertas conversiones de fotografías de Taste y no impide usar
  sus instrucciones, recursos ni las comprobaciones realizadas.

No se instalaron herramientas globalmente. En otro checkout, restaurar sólo
las herramientas locales revisadas desde la raíz:

```powershell
npm.cmd ci --prefix .agents/tooling --ignore-scripts --no-audit --no-fund
npm.cmd --prefix .agents/tooling run validate
```

Los archivos versionables de las skills ya contienen sus datos y referencias;
no hace falta volver a ejecutar los instaladores. `node_modules` y la caché
local están ignorados. No se modificaron POM, dependencias de DonaTrack ni PATH.

Ejemplo de consulta local sin persistencia:

```powershell
& ./.agents/tooling/python.ps1 .agents/skills/ui-ux-pro-max/scripts/search.py 'form accessibility keyboard labels' --domain ux --max-results 2
node .agents/tooling/impeccable.mjs --version
```

## Hooks y efectos secundarios

- **No hay hooks registrados o habilitados**, ni archivos de permisos o
  sandbox nuevos. No se creó `.codex/config.toml`, `.codex/hooks.json`,
  `.agents/hooks.json` ni configuración de Claude.
- Se retiró el `Stop` hook del frontmatter original de Taste. Los scripts
  `gate.mjs` y sus referencias se conservan como recursos upstream, sin
  registrarlos ni ejecutarlos; no se creó estado `.taste-skill`.
- Se reemplazaron los launchers de Impeccable por adaptadores locales que
  verifican el motor de npm y deshabilitan telemetría. No hay descarga
  automática al directorio global `~/.impeccable`.
- Las consultas al catálogo remoto, los scripts de fotografías, las capturas,
  `init`, `document`, `world`, `live`, `pin`, `hooks`, `deal` y el gate pueden
  escribir o usar red/procesos. No se ejecutaron como pruebas de instalación.
- Algunos checks de navegador de Taste pasan `--no-sandbox` a Chromium.
  No se ejecutaron. `AGENTS.md` indica usar el navegador normal disponible
  y revisar cualquier script antes de autorizar una ejecución diferente.

La instalación no constituye autorización para activar estos mecanismos.

## Verificaciones realizadas

| Comprobación | Resultado |
| --- | --- |
| `quick_validate.py` oficial de skill-creator sobre las cuatro skills | Cuatro válidas |
| `npm.cmd --prefix .agents/tooling run validate` | Metadatos, recursos, enlaces, 1.773 archivos e integridad SHA-256 correctos; sólo adaptaciones documentadas |
| Comparación de Taste con el árbol del commit upstream | Ningún recurso faltante |
| Búsqueda de UI UX Pro Max, sin `--persist` | Dos resultados de accesibilidad, sin escribir archivos |
| `validate_data.py` de UI UX Pro Max | 12 archivos de dominio, 22 stacks y `ui-reasoning.csv` válidos |
| Taste `start.mjs types --page service` | Lectura del catálogo local correcta, sin crear estado |
| `node --check` sobre `start.mjs` y `consistency.mjs` | Sintaxis válida; el check de navegador no se ejecutó |
| Launcher Node y launcher Windows de Impeccable, `--version` | `4.10.0`; motor fijado y checksum correcto |
| `skills list --agent codex --json` | Cuatro skills en ámbito project; esto no es el selector real de Codex |
| `npm ls --depth=0` en tooling | Cuatro dependencias directas correctas |
| `git diff develop`, revisión de ignorados y estado Git | Sin diferencias en archivos previamente versionados; recursos de skills versionables y `node_modules` ignorado |

PyYAML `6.0.3`, requerido únicamente por el validador oficial de skill-creator,
se usó desde una carpeta temporal aislada. No se añadió como dependencia del
proyecto ni se instaló globalmente. El validador local usa el paquete `yaml`
fijado en tooling y se puede ejecutar sin PyYAML.

No se ejecutaron pruebas que generen UI, datos, capturas, servidores ni cambios
en la aplicación. No se modificaron bases de datos, Docker, APIs o despliegue.

## Archivos y control de cambios

Todo es nuevo y queda sin staging ni commits:

- `AGENTS.md`: arquitectura, precedencia, responsabilidades y control de ejecución.
- `.agents/skills/`: las cuatro skills con recursos, referencias y licencias.
- `.agents/sources.lock.json`: procedencia, versiones y hashes upstream/locales.
- `.agents/README.md`: esta guía e informe.
- `.agents/.gitignore`: caché local y bytecode Python.
- `.agents/tooling/package.json`, `package-lock.json`, `.npmrc`, `.gitignore`:
  herramientas locales reproducibles, lifecycle scripts deshabilitados.
- `.agents/tooling/python.ps1`, `impeccable.mjs`: adaptadores locales.
- `.agents/tooling/validate.mjs`: validación de sólo lectura.
- `.agents/tooling/prepare-vendored.mjs`: preparación explícita desde un staging
  revisado. Rechaza una instalación existente; no es un updater automático.

Para actualizar, descargar la versión deseada en staging, revisar el código y
los efectos, comparar con las adaptaciones y registrar la nueva procedencia.
No ejecutar `uipro update` (puede instalar globalmente), `skills update`, ni
`impeccable update` sobre esta copia sin revisión; pueden reemplazar adaptadores
o reincorporar hooks. No regenerar hashes sólo para ocultar una diferencia.

Pendiente: abrir una nueva sesión de Codex en DonaTrack y comprobar que las
cuatro aparezcan en el selector. No se hicieron commits, push, PR ni merge.
