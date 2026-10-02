package ar.edu.utn.frba.dds.webclient.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/entidad/")
public class EntidadViewController {

  @GetMapping
  public String dashboard() {
    return "entidad/dashboard";
  }

  @GetMapping("/donaciones")
  public String donaciones() {
    return "entidad/donaciones";
  }

  // TODO Etapa 9: pasa a ser /entidad/donaciones/{id}.
  @GetMapping("/donaciones/detalle")
  public String donacionDetalle() {
    return "entidad/donacion-detalle";
  }

  public String necesidades() {
    return "entidad/necesidades";
  }

  public String necesidadNueva() {
    return "entidad/necesidad-nueva";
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
