package ar.edu.utn.frba.dds.webclient.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Panel de la persona donante. Por ahora sirve el maquetado con datos
 * estaticos; a partir de la Etapa 6 los datos vienen de las APIs.
 */
@Controller
@RequestMapping("/donante")
public class DonanteViewController {

  @GetMapping
  public String dashboard() {
    return "donante/dashboard";
  }

  @GetMapping("/donaciones")
  public String donaciones() {
    return "donante/donaciones";
  }

  // TODO Etapa 9: pasa a ser /donante/donaciones/{id}.
  @GetMapping("/donaciones/detalle")
  public String donacionDetalle() {
    return "donante/donacion-detalle";
  }

  @GetMapping("/entidades")
  public String entidades() {
    return "donante/entidades";
  }

  @GetMapping("/incentivos")
  public String incentivos() {
    return "donante/incentivos";
  }

  @GetMapping("/seguimiento")
  public String seguimiento() {
    return "donante/seguimiento";
  }

  @GetMapping("/perfil")
  public String perfil() {
    return "donante/perfil";
  }

  @GetMapping("/como-donar")
  public String comoDonar() {
    return "donante/como-donar";
  }
}
