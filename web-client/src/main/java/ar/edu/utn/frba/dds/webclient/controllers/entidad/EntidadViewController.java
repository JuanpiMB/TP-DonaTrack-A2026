
package ar.edu.utn.frba.dds.webclient.controllers.entidad;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienPedidoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionAsignadaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.DonacionesApiService;
import ar.edu.utn.frba.dds.webclient.services.NecesidadService;

import jakarta.servlet.http.HttpSession;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/entidad")
@PreAuthorize("hasRole('ENTIDAD')")
@RequiredArgsConstructor
public class EntidadViewController {

  private final NecesidadService necesidadService;
  private final DonacionesApiService donacionesApiService;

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
  public String donaciones(Model model) {

    try {

      // Consultar las asignaciones confirmadas
      // de la entidad autenticada.

      List<DonacionAsignadaDTO> donaciones =
              donacionesApiService.obtenerMisDonacionesAsignadas();

      if (donaciones == null) {
        donaciones = Collections.emptyList();
      }

      // Enviar el listado real a Thymeleaf.

      model.addAttribute(
              "donacionesAsignadas",
              donaciones
      );

      model.addAttribute(
              "totalDonacionesAsignadas",
              donaciones.size()
      );

    } catch (ServicioException e) {

      // Distinguir un error de una lista vacía real.

      model.addAttribute(
              "donacionesAsignadas",
              Collections.emptyList()
      );

      model.addAttribute(
              "totalDonacionesAsignadas",
              null
      );

      model.addAttribute(
              "mensajeDonacionesError",
              "No pudimos consultar las donaciones asignadas. "
                      + "Intentá nuevamente."
      );
    }

    return "entidad/donaciones";
  }


  @GetMapping("/donaciones/detalle")
  public String donacionDetalle() {
    return "entidad/donacion-detalle";
  }

  @GetMapping("/notificaciones")
  public String notificaciones() {
    return "entidad/notificaciones";
  }

  @GetMapping("/seguimiento")
  public String seguimiento() {
    return "entidad/seguimiento";
  }

  @GetMapping("/perfil")
  public String perfil() {
    return "entidad/perfil";
  }
}
