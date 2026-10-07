package ar.edu.utn.frba.dds.webclient.controllers.entidad;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/entidad")
@PreAuthorize("hasRole('ENTIDAD')")
public class EntidadViewController {

  @GetMapping
  public String dashboard() {
    return "entidad/dashboard";
  }

  @GetMapping("/donaciones")
  public String donaciones() {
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
