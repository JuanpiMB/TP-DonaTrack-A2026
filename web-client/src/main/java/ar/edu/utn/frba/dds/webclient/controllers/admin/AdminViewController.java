package ar.edu.utn.frba.dds.webclient.controllers.admin;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminViewController {

  @GetMapping
  public String dashboard() {
    return "administrador/dashboard";
  }

  @GetMapping("/donantes/nuevo")
  public String donanteNuevo() {
    return "administrador/donante-nuevo";
  }

  @GetMapping("/donantes/importar")
  public String donantesImportar() {
    return "administrador/donantes-importar";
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
