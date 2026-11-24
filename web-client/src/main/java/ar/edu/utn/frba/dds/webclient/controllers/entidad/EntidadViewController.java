
package ar.edu.utn.frba.dds.webclient.controllers.entidad;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienPedidoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionAsignadaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.EstadoDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.DetalleDonacionEntidadVista;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.FiltroEstadoVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.DetalleDonacionEntidadService;
import ar.edu.utn.frba.dds.webclient.services.NecesidadService;
import ar.edu.utn.frba.dds.webclient.services.NotificacionesEntidadService;
import ar.edu.utn.frba.dds.webclient.services.PerfilService;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;

import jakarta.servlet.http.HttpSession;

import java.util.*;
import java.util.stream.Stream;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entidad")
@PreAuthorize("hasRole('ENTIDAD')")
@RequiredArgsConstructor
public class EntidadViewController {

  private final NecesidadService necesidadService;
  private final DonacionesApiService donacionesApiService;
  private final DetalleDonacionEntidadService detalleDonacionEntidadService;
  private final NotificacionesEntidadService notificacionesEntidadService;
  private final PerfilService perfilService;

  // DASHBOARD

  @GetMapping
  public String dashboard(Model model, HttpSession sesion) {

    Object nombre = sesion.getAttribute("nombre");

    model.addAttribute(
            "nombreEntidad",
            nombre != null ? nombre.toString() : "tu organización"
    );

    UUID idEntidad = obtenerIdEntidad(sesion);

    if (idEntidad == null) {
      return "redirect:/login";
    }

    // OBTENER NECESIDADES REALES

    try {

      List<NecesidadDTO> necesidades =
              necesidadService.obtenerNecesidad(idEntidad);

      if (necesidades == null) {
        necesidades = Collections.emptyList();
      }

      List<NecesidadDTO> necesidadesActivas =
              necesidades.stream()
                      .filter(Objects::nonNull)
                      .filter(this::estaActiva)
                      .toList();

      long recurrentes = necesidadesActivas.stream()
              .filter(n -> !n.isEsExtraordinaria())
              .count();

      long extraordinarias = necesidadesActivas.stream()
              .filter(NecesidadDTO::isEsExtraordinaria)
              .count();

      List<NecesidadDTO> necesidadesResumen =
              necesidadesActivas.stream()
                      .limit(3)
                      .toList();

      model.addAttribute(
              "necesidadesResumen",
              necesidadesResumen
      );

      model.addAttribute(
              "totalNecesidadesActivas",
              necesidadesActivas.size()
      );

      model.addAttribute(
              "totalRecurrentes",
              recurrentes
      );

      model.addAttribute(
              "totalExtraordinarias",
              extraordinarias
      );

    } catch (ServicioException e) {

      model.addAttribute(
              "necesidadesResumen",
              Collections.emptyList()
      );

      model.addAttribute(
              "totalNecesidadesActivas",
              null
      );

      model.addAttribute(
              "totalRecurrentes",
              null
      );

      model.addAttribute(
              "totalExtraordinarias",
              null
      );

      model.addAttribute(
              "mensajeDashboardError",
              "No pudimos cargar las necesidades de tu organización."
      );
    }

    // NUEVO: OBTENER DONACIONES ASIGNADAS

    try {

      List<DonacionAsignadaDTO> donacionesAsignadas =
              donacionesApiService.obtenerMisDonacionesAsignadas();

      if (donacionesAsignadas == null) {
        donacionesAsignadas = Collections.emptyList();
      }

      long totalEntregasEnCamino = donacionesAsignadas.stream()
              .filter(d -> "EN_TRASLADO".equals(d.estado()))
              .count();

      long totalDonacionesRecibidas = donacionesAsignadas.stream()
              .filter(d -> "ENTREGADA".equals(d.estado()))
              .count();

      model.addAttribute(
              "totalEntregasEnCamino",
              totalEntregasEnCamino
      );
      model.addAttribute(
              "totalDonacionesRecibidas",
              totalDonacionesRecibidas
      );

      // Cantidad de donaciones asignadas
      // a la entidad autenticada.

      model.addAttribute(
              "totalDonacionesAsignadas",
              donacionesAsignadas.size()
      );

      // Preparar hasta tres donaciones para
      // mostrarlas posteriormente en el dashboard.

      model.addAttribute(
              "donacionesAsignadasResumen",
              donacionesAsignadas.stream()
                      .limit(3)
                      .toList()
      );

    } catch (ServicioException e) {

      // Si falla esta consulta, no inventamos
      // una cantidad de donaciones.

      model.addAttribute(
              "totalEntregasEnCamino",
              null
      );
      model.addAttribute(
              "totalDonacionesRecibidas",
              null
      );

      model.addAttribute(
              "totalDonacionesAsignadas",
              null
      );

      model.addAttribute(
              "donacionesAsignadasResumen",
              Collections.emptyList()
      );

      model.addAttribute(
              "mensajeDonacionesError",
              "No pudimos cargar las donaciones asignadas."
      );
    }

    return "entidad/dashboard";
  }

  // DETERMINAR SI UNA NECESIDAD SIGUE ACTIVA

  private boolean estaActiva(NecesidadDTO necesidad) {

    if (!necesidad.isEsExtraordinaria()) {
      return true;
    }

    List<BienPedidoDTO> bienes =
            necesidad.getBienesPedidos();

    if (bienes == null || bienes.isEmpty()) {
      return true;
    }

    return bienes.stream()
            .anyMatch(bien -> {

              if (bien == null
                      || bien.getCantidadSolicitada() == null) {
                return true;
              }

              int cubierta =
                      bien.getCantidadCubierta() != null
                              ? bien.getCantidadCubierta()
                              : 0;

              return cubierta < bien.getCantidadSolicitada();
            });
  }

  // OBTENER ID DE LA ENTIDAD AUTENTICADA

  private UUID obtenerIdEntidad(HttpSession sesion) {

    Object idDominio = sesion.getAttribute("idDominio");

    if (idDominio == null) {
      return null;
    }

    try {

      return UUID.fromString(idDominio.toString());

    } catch (IllegalArgumentException e) {

      return null;
    }
  }

  // OTRAS PÁGINAS DE ENTIDAD


  @GetMapping("/donaciones")
  public String donaciones(
          @RequestParam(required = false) String estado,
          @RequestParam(name = "q", required = false) String texto,
          @RequestParam(required = false) String subcategoria,
          Model model) {

    // Normalizar los filtros de la URL (un estado inválido se ignora).
    String filtroEstado = esEstadoValido(estado) ? estado : null;
    String filtroTexto = texto != null && !texto.isBlank() ? texto.trim() : null;
    String filtroSubcategoria =
            subcategoria != null && !subcategoria.isBlank() ? subcategoria : null;

    model.addAttribute("filtroEstado", filtroEstado);
    model.addAttribute("filtroTexto", filtroTexto);
    model.addAttribute("filtroSubcategoria", filtroSubcategoria);

    try {

      List<DonacionAsignadaDTO> todas =
              donacionesApiService.obtenerMisDonacionesAsignadas();

      if (todas == null) {
        todas = Collections.emptyList();
      }

      List<DonacionAsignadaDTO> filtradas = todas.stream()
              .filter(d -> filtroEstado == null || d.tieneEstado(filtroEstado))
              .filter(d -> filtroSubcategoria == null
                      || filtroSubcategoria.equals(d.subcategoria()))
              .filter(d -> filtroTexto == null || contieneTexto(d, filtroTexto))
              .toList();

      model.addAttribute("donacionesAsignadas", filtradas);
      model.addAttribute("totalDonacionesAsignadas", todas.size());
      model.addAttribute("hayFiltros",
              filtroEstado != null || filtroTexto != null || filtroSubcategoria != null);
      model.addAttribute("filtrosEstado", filtrosEstado(todas, filtroEstado));
      model.addAttribute("subcategoriasDisponibles", todas.stream()
              .map(DonacionAsignadaDTO::subcategoria)
              .filter(Objects::nonNull)
              .distinct()
              .sorted()
              .toList());

    } catch (ServicioException e) {

      model.addAttribute("donacionesAsignadas", Collections.emptyList());
      model.addAttribute("totalDonacionesAsignadas", null);
      model.addAttribute("hayFiltros", false);
      model.addAttribute("filtrosEstado", Collections.emptyList());
      model.addAttribute("subcategoriasDisponibles", Collections.emptyList());
      model.addAttribute("mensajeDonacionesError",
              "No pudimos consultar las donaciones asignadas. Intentá nuevamente.");
    }

    return "entidad/donaciones";
  }


  @GetMapping("/donaciones/{idDonacion}")
  public String donacionDetalle(@PathVariable UUID idDonacion, Model model) {

    try {
      Optional<DetalleDonacionEntidadVista> detalle =
          detalleDonacionEntidadService.detalle(idDonacion);

      if (detalle.isEmpty()) {
        return "redirect:/entidad/donaciones";
      }

      model.addAttribute("detalle", detalle.get());

    } catch (ServicioException e) {
      model.addAttribute("mensajeDonacionesError",
          "No pudimos cargar el detalle de la donación.");
    }

    return "entidad/donacion-detalle";
  }

  @GetMapping("/notificaciones")
  public String notificaciones(Model model) {

    try {
      model.addAttribute("notificaciones", notificacionesEntidadService.notificaciones());
    } catch (ServicioException e) {
      model.addAttribute("notificaciones", Collections.emptyList());
      model.addAttribute("mensajeNotificacionesError",
          "No pudimos consultar tus notificaciones. Intentá nuevamente.");
    }

    return "entidad/notificaciones";
  }

  @GetMapping("/perfil")
  public String perfil(Model model, HttpSession sesion) {

    UUID idEntidad = obtenerIdEntidad(sesion);

    if (idEntidad == null) {
      return "redirect:/login";
    }

    try {
      model.addAttribute("entidad", donacionesApiService.obtenerEntidad(idEntidad));
    } catch (ServicioException e) {
      model.addAttribute("mensajePerfilError",
          "No pudimos cargar los datos de tu organización.");
    }

    // Mismo criterio de "activa" que el dashboard.
    try {
      List<NecesidadDTO> necesidades = necesidadService.obtenerNecesidad(idEntidad);
      model.addAttribute("totalNecesidadesActivas",
          necesidades == null ? 0L : necesidades.stream()
                                     .filter(Objects::nonNull)
                                     .filter(this::estaActiva)
                                     .count());
    } catch (ServicioException e) {
      model.addAttribute("totalNecesidadesActivas", null);
    }

    try {
      List<DonacionAsignadaDTO> asignadas =
          donacionesApiService.obtenerMisDonacionesAsignadas();
      model.addAttribute("totalDonacionesRecibidas",
          asignadas == null ? 0L : contarPorEstado(asignadas, "ENTREGADA"));
    } catch (ServicioException e) {
      model.addAttribute("totalDonacionesRecibidas", null);
    }

    if (!model.containsAttribute("erroresPerfil")) {
      model.addAttribute("erroresPerfil", Map.of());
    }
    return "entidad/perfil";
  }

  @PostMapping("/perfil")
  public String guardarPerfil(@RequestParam(required = false) String razonSocial,
                              @RequestParam(required = false) String direccion,
                              HttpSession sesion, RedirectAttributes redirect) {
    UUID idEntidad = obtenerIdEntidad(sesion);
    if (idEntidad == null) {
      return "redirect:/login";
    }
    try {
      sesion.setAttribute("nombre", perfilService.actualizarEntidad(idEntidad, razonSocial, direccion));
      redirect.addFlashAttribute("mensaje", "Guardamos los datos de tu organización");
      redirect.addFlashAttribute("tipoMensaje", "exito");
    } catch (ValidacionException e) {
      redirect.addFlashAttribute("perfilEnviado", Map.of(
          "razonSocial", Objects.toString(razonSocial, ""),
          "direccion", Objects.toString(direccion, "")));
      redirect.addFlashAttribute("erroresPerfil", e.getErrores());
      redirect.addFlashAttribute("mensaje", "Revisá los datos marcados");
      redirect.addFlashAttribute("tipoMensaje", "error");
    } catch (ServicioException e) {
      redirect.addFlashAttribute("mensaje", "No pudimos guardar los datos");
      redirect.addFlashAttribute("detalleMensaje",
          "El servicio no está respondiendo. Probá de nuevo en unos minutos.");
      redirect.addFlashAttribute("tipoMensaje", "error");
    }
    return "redirect:/entidad/perfil";
  }

  private boolean esEstadoValido(String estado) {
    if (estado == null) {
      return false;
    }
    return Arrays.stream(EstadoDonacionVista.values())
            .anyMatch(e -> e.name().equals(estado));
  }

  private boolean contieneTexto(DonacionAsignadaDTO donacion, String texto) {
    String buscado = texto.toLowerCase(Locale.ROOT);
    return Stream.of(donacion.descripcionBien(), donacion.subcategoria(), donacion.categoria())
            .filter(Objects::nonNull)
            .anyMatch(campo -> campo.toLowerCase(Locale.ROOT).contains(buscado));
  }

  private long contarPorEstado(List<DonacionAsignadaDTO> donaciones, String estado) {
    return donaciones.stream()
            .filter(d -> d.tieneEstado(estado))
            .count();
  }

  // "Todas" + un filtro por cada estado con al menos una donación
  // (o el activo, aunque haya quedado en cero).
  private List<FiltroEstadoVista> filtrosEstado(
          List<DonacionAsignadaDTO> todas, String filtroEstado) {

    List<FiltroEstadoVista> filtros = new ArrayList<>();
    filtros.add(new FiltroEstadoVista(null, "Todas", todas.size(), filtroEstado == null));

    for (EstadoDonacionVista estado : EstadoDonacionVista.values()) {
      long cantidad = contarPorEstado(todas, estado.name());
      boolean activo = estado.name().equals(filtroEstado);
      if (cantidad > 0 || activo) {
        filtros.add(new FiltroEstadoVista(estado.name(), estado.getTexto(), cantidad, activo));
      }
    }
    return filtros;
  }
}