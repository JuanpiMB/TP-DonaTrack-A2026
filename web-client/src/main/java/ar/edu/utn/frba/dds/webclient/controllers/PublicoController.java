package ar.edu.utn.frba.dds.webclient.controllers;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.MapaEntregasService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class PublicoController {

  private final MapaEntregasService mapaEntregasService;

  @GetMapping("/")
  public String landing(Model model) {
    try {
      model.addAttribute("entidadesEnMapa", mapaEntregasService.entidadesConEntregas());
    } catch (ServicioException e) {
      model.addAttribute("entidadesEnMapa", List.of());
      model.addAttribute("mapaConError", true);
    }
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
