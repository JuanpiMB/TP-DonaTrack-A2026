# DonaTrack: instrucciones para agentes

## Arquitectura y alcance

Proyecto del TP Anual 2026 de Diseño de Sistemas de Información, UTN FRBA.
El frontend es `web-client`: Java 21, Spring Boot 3.2.5, Spring MVC y
Thymeleaf con renderizado del lado del servidor. Usa CSS propio y JavaScript
liviano; no tiene un pipeline Node de aplicación.

- Conservar MVC/SSR y el cliente desacoplado de la lógica de negocio.
- Consumir las APIs REST existentes a través de los servicios del cliente.
  No replicar reglas de dominio, persistencia ni autorización en el navegador.
- Mantener Thymeleaf, sus modelos, formularios, rutas y protección CSRF.
  No introducir React, Next.js, Tailwind ni otros frameworks por recomendación
  de una skill. Las dependencias nuevas requieren una necesidad concreta y
  autorización dentro de la tarea.
- Reutilizar `templates/layout`, `templates/fragments`, `static/css/tokens`,
  `static/css/componentes` y la identidad existente antes de crear alternativas.
- Diseñar para personas donantes, entidades beneficiarias y administradores;
  preservar también el flujo de choferes que ya existe.
- Navegación de hasta tres niveles de profundidad: inicio del rol, sección,
  detalle o acción. Esto se refiere a la jerarquía de navegación, no al número
  de segmentos técnicos de una URL.
- Responsive en escritorio, tablet y móvil; accesibilidad WCAG AA; estados de
  carga, éxito, error y vacío. No depender sólo del color o del hover.

Estos requisitos y el pedido concreto prevalecen sobre sugerencias estéticas
de las skills externas. No reemplazar los datos reales del dominio por reglas
de demostración, ni aplicar alturas de pantalla, animaciones o fotografía de
marketing obligatorias a formularios y paneles operativos.

## Skills locales y responsabilidades

Las cuatro están en `.agents/skills/`; leer sólo las pertinentes a la tarea:

1. `donatrack-web-structure`: estructura, navegación, jerarquía, rutas y flujos.
2. `ui-ux-pro-max`: consultar patrones UX y sistema de diseño; adaptar los
   resultados a los tokens y tecnología existentes.
3. `design-taste-frontend`: criterio visual y refinamiento dentro de la
   identidad acordada, sin imponer una nueva arquitectura.
4. `impeccable`: evaluación y auditoría; el pulido que modifica archivos se
   realiza sólo cuando forma parte del pedido. Una auditoría solicita hallazgos,
   no autoriza correcciones automáticas.

No es obligatorio ejecutar las cuatro para un cambio pequeño. Ante una
contradicción, conservar los requisitos de DonaTrack y explicar la adaptación.
Guía de uso, versiones, comandos y verificación: [`.agents/README.md`](.agents/README.md).

## Ejecución de herramientas de skills

- Instalación local de herramientas en `.agents/tooling`, separada de los POM
  y del runtime de DonaTrack. Restauración: `npm.cmd ci --prefix .agents/tooling
  --ignore-scripts --no-audit --no-fund`. No instalar herramientas globalmente.
- Python en Windows: usar `& ./.agents/tooling/python.ps1` para los scripts
  de UI UX Pro Max. Resuelve Python instalado o el incluido con Codex, sin
  modificar el PATH ni descargar runtimes.
- Impeccable: usar los launchers locales incluidos en la skill o
  `node .agents/tooling/impeccable.mjs`. Sólo ejecutan el motor fijado en
  `node_modules`, validado por SHA-256; no descargan binarios ni usan cachés
  globales. Si falta, informar y restaurar las dependencias locales revisadas.
- No habilitar hooks de Taste/Impeccable, cambiar políticas de aprobación o
  sandbox, ni ejecutar herramientas con elevación. Los hooks no se instalaron.
  Su activación futura requiere un pedido y revisión explícitos.
- Antes de ejecutar un script externo, revisar su efecto y su alcance.
  Comandos `deal`, `gate --start`, `init`, `document`, `world`, `live`, `shot`,
  `pin`, `hooks` y similares pueden escribir archivos, abrir servidores o
  acceder a la red: no son verificaciones de instalación de sólo lectura.
- Los scripts de Taste incluyen opciones de Chromium `--no-sandbox`; no
  ejecutarlos automáticamente. Preferir las herramientas de navegador
  disponibles con su configuración normal para revisar las interfaces.
- No enviar código, datos de usuarios, credenciales ni archivos del proyecto
  a servicios externos como parte de una consulta de diseño.
- La instalación de skills no autoriza a tocar código funcional, bases de
  datos, Docker, APIs o despliegue, ni a crear commits, push, PR o merge.

## Validación de esta configuración

Desde la raíz: `npm.cmd --prefix .agents/tooling run validate`.
Valida metadatos, recursos, integridad y ausencia de hooks; no ejecuta los
scripts externos ni modifica archivos. `git diff` y `git status` permiten
comprobar el alcance de los cambios antes de versionarlos.
