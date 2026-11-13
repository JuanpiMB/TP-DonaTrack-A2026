package ar.edu.utn.frba.dds.webclient.controllers.entidad;

import ar.edu.utn.frba.dds.webclient.dto.views.seguimiento.MapaSeguimientoVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.SeguimientoEntidadService;
import ar.edu.utn.frba.dds.webclient.services.api.LogisticaApiService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entidad/seguimiento")
@PreAuthorize("hasRole('ENTIDAD')")
@RequiredArgsConstructor
public class SeguimientoEntidadController {

  private final SeguimientoEntidadService seguimientoEntidadService;
  private final LogisticaApiService logisticaApiService;

  @GetMapping
  public String seguimiento(Model model) {
    try {
      model.addAttribute("seguimiento", seguimientoEntidadService.seguimiento());
    } catch (ServicioException e) {
      model.addAttribute("mensaje", "No pudimos cargar tus entregas");
      model.addAttribute("detalleMensaje",
          "El servicio de logística no está respondiendo. Probá de nuevo en unos minutos.");
      model.addAttribute("tipoMensaje", "error");
    }
    return "entidad/seguimiento";
  }

  @GetMapping("/posiciones")
  @ResponseBody
  public MapaSeguimientoVista posiciones() {
    return seguimientoEntidadService.seguimiento().getMapa();
  }

  @PostMapping("/{idEntrega}/confirmar")
  public String confirmar(@PathVariable UUID idEntrega,
                          @RequestParam(name = "fotos", required = false) List<MultipartFile> fotos,
                          RedirectAttributes atributos) {
    List<MultipartFile> elegidas = elegidas(fotos);
    if (elegidas.isEmpty()) {
      atributos.addFlashAttribute("entregaSinFotos", idEntrega);
      return "redirect:/entidad/seguimiento";
    }
    try {
      logisticaApiService.confirmarRecepcion(idEntrega, elegidas);
      atributos.addFlashAttribute("mensajeExito",
          "Confirmamos la recepción. Les avisamos a los donantes.");
    } catch (ServicioException e) {
      atributos.addFlashAttribute("mensajeError", switch (estadoHttp(e)) {
        case 400 -> "Revisá las fotos: hasta 5, en JPG, PNG o WEBP.";
        case 409 -> "Esta entrega ya no está en traslado. Recargá la página.";
        default -> "No pudimos confirmar la recepción. Intentá nuevamente.";
      });
    }
    return "redirect:/entidad/seguimiento";
  }

  @PostMapping("/{idEntrega}/no-recibida")
  public String noRecibida(@PathVariable UUID idEntrega,
                           @RequestParam(required = false) String motivo,
                           @RequestParam(defaultValue = "false") boolean replanificable,
                           RedirectAttributes atributos) {

    if (motivo == null || motivo.isBlank()) {
      atributos.addFlashAttribute("mensajeError",
          "Contanos el motivo para poder registrarlo.");
      return "redirect:/entidad/seguimiento";
    }

    try {
      logisticaApiService.marcarNoSatisfactoria(idEntrega, motivo, replanificable);
      atributos.addFlashAttribute("mensajeExito",
          "Registramos que la entrega no fue satisfactoria.");
    } catch (ServicioException e) {
      atributos.addFlashAttribute("mensajeError",
          "No pudimos registrar el informe. Intentá nuevamente.");
    }
    return "redirect:/entidad/seguimiento";
  }

  // Sin archivos elegidos el navegador igual manda una parte vacía
  private static List<MultipartFile> elegidas(List<MultipartFile> fotos) {
    return fotos == null ? List.of() : fotos.stream().filter(foto -> !foto.isEmpty()).toList();
  }

  private static int estadoHttp(ServicioException e) {
    return e.getCause() instanceof WebClientResponseException respuesta
        ? respuesta.getStatusCode().value()
        : 0;
  }
}
