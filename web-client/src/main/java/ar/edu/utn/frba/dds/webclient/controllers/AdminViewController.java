package ar.edu.utn.frba.dds.webclient.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Panel de la persona administradora. Por ahora sirve el maquetado con datos
 * estaticos; a partir de la Etapa 6 los datos vienen de las APIs.
 */
@Controller
@RequestMapping("/admin")
public class AdminViewController {

  @GetMapping
  public String dashboard() {
    return "administrador/dashboard";
  }

  @GetMapping("/donaciones")
  public String donaciones() {
    return "administrador/donaciones";
  }

  @GetMapping("/donaciones/nueva")
  public String donacionNueva() {
    return "administrador/donacion-nueva";
  }

  @GetMapping("/donantes/nuevo")
  public String donanteNuevo() {
    return "administrador/donante-nuevo";
  }

  @GetMapping("/donantes/importar")
  public String donantesImportar() {
    return "administrador/donantes-importar";
  }

  @GetMapping("/camiones")
  public String camiones() {
    return "administrador/camiones";
  }

  @GetMapping("/ranking")
  public String ranking() {
    return "administrador/ranking";
  }

  @GetMapping("/perfil")
  public String perfil() {
    return "administrador/perfil";
  }
}
