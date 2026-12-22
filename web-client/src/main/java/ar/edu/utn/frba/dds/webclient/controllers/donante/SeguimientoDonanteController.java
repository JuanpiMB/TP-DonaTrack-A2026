package ar.edu.utn.frba.dds.webclient.controllers.donante;

import ar.edu.utn.frba.dds.webclient.dto.views.seguimiento.MapaSeguimientoVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.SeguimientoDonanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/donante/seguimiento")
@PreAuthorize("hasRole('DONANTE')")
@RequiredArgsConstructor
public class SeguimientoDonanteController {

  private final SeguimientoDonanteService seguimientoDonanteService;

  @GetMapping
  public String seguimiento(Model model) {
    try {
      model.addAttribute("seguimiento", seguimientoDonanteService.seguimiento());
    } catch (ServicioException e) {
      model.addAttribute("mensaje", "No pudimos cargar tus entregas");
      model.addAttribute("detalleMensaje",
          "El servicio de logística no está respondiendo. Probá de nuevo en unos minutos.");
      model.addAttribute("tipoMensaje", "error");
    }
    return "donante/seguimiento";
  }

  @GetMapping("/posiciones")
  @ResponseBody
  public MapaSeguimientoVista posiciones() {
    return seguimientoDonanteService.seguimiento().getMapa();
  }
}
