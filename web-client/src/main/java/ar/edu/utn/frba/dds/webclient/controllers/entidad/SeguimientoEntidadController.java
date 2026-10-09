package ar.edu.utn.frba.dds.webclient.controllers.entidad;

import ar.edu.utn.frba.dds.webclient.dto.views.seguimiento.MapaSeguimientoVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.SeguimientoEntidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/entidad/seguimiento")
@PreAuthorize("hasRole('ENTIDAD')")
@RequiredArgsConstructor
public class SeguimientoEntidadController {

  private final SeguimientoEntidadService seguimientoEntidadService;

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
}
