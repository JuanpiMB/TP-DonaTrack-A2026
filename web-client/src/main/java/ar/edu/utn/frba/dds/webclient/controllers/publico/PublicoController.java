package ar.edu.utn.frba.dds.webclient.controllers.publico;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Paginas accesibles sin iniciar sesion: landing, galeria publica,
 * informacion legal y el styleguide interno.
 */
@Controller
public class PublicoController {

  @GetMapping("/")
  public String landing() {
    return "publico/index";
  }

  @GetMapping("/galeria")
  public String galeria() {
    return "publico/galeria";
  }

  // TODO Etapa 9: pasa a ser /donacion-publica/{id} con el detalle real.
  @GetMapping("/donacion-publica")
  public String donacionPublica() {
    return "publico/donacion-publica";
  }

  @GetMapping("/legal/terminos")
  public String terminos() {
    return "legal/terminos";
  }

  @GetMapping("/legal/privacidad")
  public String privacidad() {
    return "legal/privacidad";
  }

  @GetMapping("/interno/estilos")
  public String styleguide() {
    return "interno/estilos";
  }
}
