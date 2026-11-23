---
name: donatrack-web-structure
description: Planificar o revisar arquitectura de información, navegación, páginas, componentes, formularios y dashboards de DonaTrack respetando Spring MVC, Thymeleaf SSR y sus APIs REST. Usar para flujos por rol y estructura del frontend; no para lógica de negocio, despliegue ni reemplazar su framework.
metadata:
  version: 1.0.0
---

# DonaTrack Web Structure

Orientar la estructura antes de elegir una estética. Aplicar `AGENTS.md` y el
alcance del pedido; instalar esta skill no implica rediseñar ninguna pantalla.

## Punto de partida

Leer [references/frontend-map.md](references/frontend-map.md) al ubicar una
pantalla o un flujo. Confirmar las rutas y contratos en los controladores y
servicios actuales: el mapa es una referencia del checkout, no una autorización
para crear endpoints o capacidades que el backend no ofrece.

`web-client` usa Spring MVC, Thymeleaf SSR, fragmentos reutilizables y CSS
propio. Mantener el cliente liviano: los controladores preparan los modelos y
los servicios del cliente consumen las APIs; las reglas de negocio permanecen
en los servicios de dominio. Los scripts del navegador mejoran la interacción
sin convertirse en una segunda aplicación ni guardar secretos.

## Estructurar un pedido

1. Identificar el rol, su objetivo, datos disponibles y resultado esperado.
   Distinguir visitantes, donantes, entidades, administradores y el recorrido
   existente de choferes. No deducir permisos sólo de que un enlace sea visible.
2. Localizar la ruta, vista, modelo, formulario y fragmentos que ya cumplen
   esa función. Elegir qué se conserva y qué requiere el pedido antes de
   proponer páginas o componentes nuevos.
3. Trazar inicio del rol → sección → detalle o acción, hasta tres niveles.
   Dar una salida o retorno claro, conservar contexto de filtros y página,
   y evitar una nueva rama de navegación por cada estado de un mismo recurso.
4. Definir jerarquía de contenido: título y contexto, acción principal,
   información para decidir y acciones secundarias. En dashboards priorizar
   pendientes y tareas del rol antes que métricas decorativas. No inventar
   cantidades, estados de donación ni opciones inexistentes.
5. Especificar las variantes de carga, éxito, error y vacío, junto con la
   acción de recuperación o siguiente paso. Un servicio no disponible no es
   una lista vacía; una operación en curso no debe parecer completada.

Para un pedido de planificación, entregar un mapa de páginas/flujo y una lista
de vistas, fragmentos y datos afectados, sin editar la aplicación. Para una
implementación autorizada, reutilizar el layout y componentes existentes y
limitar las modificaciones a la funcionalidad solicitada.

## Formularios y flujos

- Conservar `th:action`, `th:object`, nombres de campos y contratos; no romper
  bindings, validación del servidor, CSRF ni redirecciones existentes.
- Agrupar por tarea, mostrar requisitos antes del envío y errores junto al
  campo con una explicación accionable. Mantener lo ingresado ante errores.
- Asociar labels y ayudas, identificar campos obligatorios y gestionar el
  foco al error o al resultado. Evitar envíos duplicados y comunicar progreso.
- En operaciones sensibles o de varios pasos, mostrar el resumen y la
  consecuencia antes de confirmar, utilizando los estados reales del backend.
- No diseñar una transición de donación que su API no soporte. Si falta un
  contrato, informar la limitación y proponer la decisión pendiente.

## Componentes, responsive y accesibilidad

- Usar `templates/layout/panel.html` y `templates/fragments/` para estructuras
  compartidas; mantener el rol activo, la navegación y el contenido de cada
  pantalla. Extraer fragmentos cuando haya reutilización real.
- Extender los tokens y clases de `static/css/` en su capa adecuada. No crear
  un segundo sistema de colores o tipografías ni incorporar Tailwind/React.
- Priorizar lectura, acciones y datos en móvil; adaptar tablas sin ocultar
  información necesaria. No reducir indiscriminadamente el tamaño del texto.
- Verificar WCAG AA: semántica y jerarquía de títulos, contraste de texto y
  controles, foco visible, teclado, nombres accesibles, mensajes asociados a
  campos y alternativas textuales. Comunicar estados mediante texto además
  de color y respetar movimiento reducido.
- Probar escritorio, tablet y móvil; incluir reflow con zoom, contenido largo,
  teclado y estados alternativos. Usar el navegador existente sin desactivar
  su sandbox ni ejecutar scripts que alteren datos para producir una captura.

## Colaboración con las otras skills

Una vez definida la estructura, `ui-ux-pro-max` aporta patrones y criterios del
sistema de diseño; `design-taste-frontend` refina la composición; `impeccable`
evalúa accesibilidad, responsive y consistencia. No trasladar a paneles de
operación las reglas de marketing sobre héroes, fotografía, efectos o secciones
de altura completa. Los requisitos de DonaTrack y del usuario prevalecen.

Al informar el resultado, distinguir lo planificado, lo implementado y lo
probado; declarar las rutas o estados que no pudieron verificarse.
