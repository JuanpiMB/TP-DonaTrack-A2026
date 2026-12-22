package ar.edu.utn.frba.dds.webclient.controllers.chofer;

import ar.edu.utn.frba.dds.webclient.dto.logistica.PosicionChoferForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.chofer.RecorridoChoferService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/chofer")
@PreAuthorize("hasRole('CHOFER')")
@RequiredArgsConstructor
public class RecorridoChoferController {

  private static final String LOGISTICA_NO_RESPONDE =
      "El servicio de logística no está respondiendo. Probá de nuevo en unos minutos.";

  private final RecorridoChoferService recorridoChoferService;

  @GetMapping
  public String recorrido(Model model) {
    try {
      model.addAttribute("rutas", recorridoChoferService.misRutas());
    } catch (ServicioException e) {
      model.addAttribute("rutas", List.of());
      model.addAttribute("mensaje", "No pudimos cargar tu recorrido");
      model.addAttribute("detalleMensaje", estadoHttp(e) == 403
          ? "Tu cuenta no tiene un camión asignado. Pedíselo a la administración."
          : LOGISTICA_NO_RESPONDE);
      model.addAttribute("tipoMensaje", "error");
    }
    return "chofer/recorrido";
  }

  @PostMapping("/rutas/{idRuta}/iniciar")
  public String iniciar(@PathVariable UUID idRuta, RedirectAttributes redirect) {
    try {
      recorridoChoferService.iniciar(idRuta);
      redirect.addFlashAttribute("mensaje", "Recorrido iniciado");
      redirect.addFlashAttribute("detalleMensaje",
          "Las donaciones pasan a En traslado y les avisamos a las entidades y a los donantes.");
      redirect.addFlashAttribute("tipoMensaje", "exito");
    } catch (ServicioException e) {
      redirect.addFlashAttribute("mensaje", "No pudimos iniciar el recorrido");
      redirect.addFlashAttribute("detalleMensaje", switch (estadoHttp(e)) {
        case 400 -> "Este recorrido ya estaba iniciado. Recargá la página.";
        case 403 -> "Este recorrido no es de tu camión.";
        default -> LOGISTICA_NO_RESPONDE;
      });
      redirect.addFlashAttribute("tipoMensaje", "error");
    }
    return "redirect:/chofer";
  }

  @PostMapping("/entregas/{idEntrega}/no-entregada")
  public String noEntregada(@PathVariable UUID idEntrega,
                            @RequestParam(required = false) String motivo,
                            RedirectAttributes redirect) {
    if (motivo == null || motivo.isBlank()) {
      redirect.addFlashAttribute("mensaje", "Falta el motivo");
      redirect.addFlashAttribute("detalleMensaje",
          "Contanos por qué no se pudo entregar para avisarles a la entidad y al donante.");
      redirect.addFlashAttribute("tipoMensaje", "error");
      return "redirect:/chofer";
    }
    try {
      recorridoChoferService.marcarNoEntregada(idEntrega, motivo.trim());
      redirect.addFlashAttribute("mensaje", "Registramos que la entrega no se pudo hacer");
      redirect.addFlashAttribute("detalleMensaje",
          "Les avisamos a la entidad, a los donantes y a la administración. La donación vuelve a planificarse.");
      redirect.addFlashAttribute("tipoMensaje", "exito");
    } catch (ServicioException e) {
      redirect.addFlashAttribute("mensaje", "No pudimos registrar la entrega fallida");
      redirect.addFlashAttribute("detalleMensaje", switch (estadoHttp(e)) {
        case 403 -> "Esta entrega no es de tu camión.";
        case 409 -> "La entrega ya no está en camino. Recargá la página.";
        default -> LOGISTICA_NO_RESPONDE;
      });
      redirect.addFlashAttribute("tipoMensaje", "error");
    }
    return "redirect:/chofer";
  }

  // La llama el navegador del chofer (GPS o simulación) cada pocos segundos
  @PostMapping("/rutas/{idRuta}/posicion")
  @ResponseBody
  public ResponseEntity<Void> posicion(@PathVariable UUID idRuta,
                                       @RequestBody PosicionChoferForm posicion) {
    try {
      recorridoChoferService.enviarPosicion(idRuta, posicion);
      return ResponseEntity.noContent().build();
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    } catch (ServicioException e) {
      int estado = estadoHttp(e);
      return ResponseEntity.status(estado == 0 ? HttpStatus.SERVICE_UNAVAILABLE.value() : estado).build();
    }
  }

  private static int estadoHttp(ServicioException e) {
    return e.getCause() instanceof WebClientResponseException respuesta
        ? respuesta.getStatusCode().value()
        : 0;
  }
}
