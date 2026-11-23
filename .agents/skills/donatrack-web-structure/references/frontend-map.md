# Mapa del frontend existente

Referencia observada en `develop`, commit `86623284694e4cc7ed808c6a002afdd51738df83`.
Las rutas se verifican en los controladores actuales antes de usarlas.

## Capas

| Responsabilidad | Ruta relativa a la raíz |
| --- | --- |
| Dependencias y framework | `pom.xml`, `web-client/pom.xml` |
| Controladores MVC | `web-client/src/main/java/ar/edu/utn/frba/dds/webclient/controllers/` |
| Servicios que llaman APIs | `web-client/src/main/java/ar/edu/utn/frba/dds/webclient/services/` y sus subcarpetas `api`, `auth`, `internal` |
| DTO y errores del cliente | `web-client/src/main/java/ar/edu/utn/frba/dds/webclient/dto/`, `exceptions/` |
| Seguridad del cliente | `web-client/src/main/java/ar/edu/utn/frba/dds/webclient/config/SecurityConfig.java` |
| Vistas SSR | `web-client/src/main/resources/templates/` |
| Layout del panel | `web-client/src/main/resources/templates/layout/panel.html` |
| Fragmentos compartidos | `web-client/src/main/resources/templates/fragments/comun.html`, `panel.html` |
| Entrada de estilos | `web-client/src/main/resources/static/css/main.css` |
| Estilos por responsabilidad | `static/css/tokens`, `base`, `layout`, `componentes`, `paginas`, `utilidades`, bajo `web-client/src/main/resources/` |
| Interacción y recursos | `web-client/src/main/resources/static/js`, `img`, `fonts`, `icons` |

Spring Boot 3.2.5, Java 21, Spring MVC, Thymeleaf y Spring Security.
Hay WebClient para llamadas HTTP, Leaflet 1.9.4 vía WebJars y recursos estáticos.
No hay aplicación React/Next ni compilación frontend con npm.
`tokens/breakpoints.css` no define una escala de breakpoints: inspeccionar las
media queries existentes en lugar de atribuirle tamaños que no contiene.

## Vistas y roles

| Rol o superficie | Vistas bajo `templates/` | Controladores bajo `controllers/` |
| --- | --- | --- |
| Público | `publico/index.html`, `publico/galeria.html`, `legal/` | `publico/PublicoController.java` |
| Acceso y recuperación | `auth/` | `auth/AuthViewController.java`, `RecuperacionClaveController.java` |
| Donante | `donante/`: dashboard, donaciones, detalle/nueva, entidades, incentivos, notificaciones, perfil, seguimiento | `donante/` |
| Entidad beneficiaria | `entidad/`: dashboard, necesidades/nueva, donaciones/detalle, seguimiento, organización, perfil, notificaciones | `entidad/` |
| Administrador | `administrador/`: dashboard, donaciones/nueva, donantes/importación, camiones, rutas, ranking y perfil | `admin/` |
| Chofer | `chofer/recorrido.html` | `chofer/RecorridoChoferController.java` |
| Errores | `error/403.html`, `404.html`, `500.html`, `layout/error.html` | Ver manejo de errores actual |

La carpeta de vistas se llama `administrador`, pero las rutas y el valor de
rol del layout usan `admin`. No derivar URLs del nombre de la carpeta.
El layout usa `rol`, `activo`, `contenido`, `modales` y `scripts`; preservar
ese contrato y los fragmentos `barra_sesion` y `sidebar_<rol>`.

## Reutilización existente

- Colores semánticos: `--color-marca`, `--color-error`, `--color-exito`,
  `--color-info`, `--color-advertencia`, `--color-foco` y sus fondos.
- Otros tokens: tipografía, espaciado, bordes/sombras y z-index.
- Componentes: botones, campos, banners, errores, modales, spinners, estados
  vacíos, tablas, paginación, filtros, métricas, mapas y línea de tiempo.
- El layout ya incluye un enlace para saltar a `#contenido` y navegación con
  `aria-current`; mantenerlos y probarlos al cambiar su estructura.

Los ejemplos de `anthropics/claude-quickstarts` fueron una referencia sugerida
por el usuario, no una dependencia ni una skill instalada. No se copió su
arquitectura ni sus ejemplos de aplicaciones.
