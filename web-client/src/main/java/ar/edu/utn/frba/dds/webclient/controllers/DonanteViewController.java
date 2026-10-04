package ar.edu.utn.frba.dds.webclient.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/donante")
@PreAuthorize("hasRole('DONANTE')")
public class DonanteViewController {

  @GetMapping
  public String dashboard() {
    return "donante/dashboard";
  }

  @GetMapping("/donaciones")
  public String donaciones() {
    return "donante/donaciones";
  }

  @GetMapping("/donaciones/detalle")
  public String donacionDetalle() {
    return "donante/donacion-detalle";
  }

  @GetMapping("/entidades")
  public String entidades() {
    return "donante/entidades";
  }

  @GetMapping("/incentivos")
  @PreAuthorize("hasAuthority('DONANTE_HUMANO')")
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
