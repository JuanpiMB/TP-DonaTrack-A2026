package ar.edu.utn.frba.dds.webclient.controllers.admin;

import ar.edu.utn.frba.dds.webclient.dto.logistica.PlanificacionEnviadaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.ResultadosPlanificacionDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.admin.RutasAdminService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/rutas")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class RutasAdminController {

  private static final String LOGISTICA_NO_RESPONDE =
      "El servicio de logística no está respondiendo. Probá de nuevo en unos minutos.";

  private final RutasAdminService rutasAdminService;

  @GetMapping
  public String rutas(Model model) {
    try {
      model.addAttribute("rutas", rutasAdminService.rutas());
      model.addAttribute("camionesDisponibles", rutasAdminService.camionesDisponibles());
      model.addAttribute("choferesPorCamion", rutasAdminService.choferesPorCamion());
      model.addAttribute("sinRuta", rutasAdminService.donacionesSinRuta());
    } catch (ServicioException e) {
      model.addAttribute("rutas", List.of());
      model.addAttribute("camionesDisponibles", List.of());
      model.addAttribute("mensaje", "No pudimos cargar las rutas");
      model.addAttribute("detalleMensaje", LOGISTICA_NO_RESPONDE);
      model.addAttribute("tipoMensaje", "error");
    }
    return "administrador/rutas";
  }

  @PostMapping("/planificar")
  public String planificar(RedirectAttributes redirect) {
    try {
      PlanificacionEnviadaDTO enviada = rutasAdminService.planificar();
      if (enviada.getLotes() == 0) {
        avisar(redirect, "No se envió ningún pedido al planificador",
            "Puede que no haya donaciones asignadas pendientes, que les falte peso, volumen o "
                + "ubicación de la entidad, o que no haya camiones activos.", "info");
      } else {
        avisar(redirect, "Pedido enviado al planificador",
            enviada.getDonaciones() + " donación(es) en " + enviada.getLotes()
                + " pedido(s). En unos segundos usá «Traer resultados».", "exito");
      }
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos pedir la planificación", LOGISTICA_NO_RESPONDE, "error");
    }
    return "redirect:/admin/rutas";
  }

  @PostMapping("/resultados")
  public String traerResultados(RedirectAttributes redirect) {
    try {
      ResultadosPlanificacionDTO resultados = rutasAdminService.traerResultados();
      if (resultados.getConError() > 0) {
        avisar(redirect, "No pudimos traer todos los resultados",
            resultados.getConError() + " pedido(s) no se pudieron consultar. Aplicados: "
                + resultados.getAplicadas() + ".", "error");
      } else if (resultados.getAplicadas() > 0 && resultados.getSinRuta() > 0) {
        avisar(redirect, "Algunas donaciones quedaron sin ruta",
            resultados.getSinRuta() + " donación(es) no entraron en ninguna ruta y vuelven a "
                + "pendiente. Mirá el motivo en «Donaciones sin ruta».", "advertencia");
      } else if (resultados.getAplicadas() > 0) {
        avisar(redirect, "Resultados aplicados",
            resultados.getAplicadas() + " pedido(s) resuelto(s). Las rutas nuevas ya se pueden iniciar.",
            "exito");
      } else if (resultados.getEnCurso() > 0) {
        avisar(redirect, "El planificador todavía está trabajando",
            "Probá de nuevo en unos segundos.", "info");
      } else {
        avisar(redirect, "No hay pedidos esperando resultado",
            "Usá «Planificar ahora» para enviar las donaciones asignadas.", "info");
      }
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos traer los resultados", LOGISTICA_NO_RESPONDE, "error");
    }
    return "redirect:/admin/rutas";
  }

  @PostMapping("/{idRuta}/iniciar")
  public String iniciar(@PathVariable UUID idRuta, RedirectAttributes redirect) {
    try {
      rutasAdminService.iniciar(idRuta);
      avisar(redirect, "Ruta iniciada",
          "Sus donaciones pasan a En traslado y se avisa a entidades y donantes.", "exito");
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos iniciar la ruta", estadoHttp(e) == 400
          ? "Esa ruta ya había sido iniciada. Recargá la página."
          : LOGISTICA_NO_RESPONDE, "error");
    }
    return "redirect:/admin/rutas";
  }

  @PostMapping("/{idRuta}/asignar-camion")
  public String asignarCamion(@PathVariable UUID idRuta,
                              @RequestParam(required = false) UUID idCamion,
                              RedirectAttributes redirect) {
    if (idCamion == null) {
      avisar(redirect, "Seleccione un camión",
              "Elegí un camión disponible de la lista antes de confirmar.", "error");
      return "redirect:/admin/rutas";
    }
    try {
      rutasAdminService.asignarCamion(idRuta, idCamion);
      avisar(redirect, "Camión asignado",
              "El camión quedó asignado a la ruta. Ya podés iniciarla.", "exito");
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos asignar el camión", estadoHttp(e) == 400
              ? "Verificá que la ruta siga planificada y que el camión esté activo."
              : LOGISTICA_NO_RESPONDE, "error");
    }
    return "redirect:/admin/rutas";
  }

  private void avisar(RedirectAttributes redirect, String mensaje, String detalle, String tipo) {
    redirect.addFlashAttribute("mensaje", mensaje);
    redirect.addFlashAttribute("detalleMensaje", detalle);
    redirect.addFlashAttribute("tipoMensaje", tipo);
  }

  private static int estadoHttp(ServicioException e) {
    return e.getCause() instanceof WebClientResponseException respuesta
        ? respuesta.getStatusCode().value()
        : 0;
  }
}
