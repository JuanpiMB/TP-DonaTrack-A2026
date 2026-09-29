package ar.edu.utn.frba.dds.webclient.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Vistas de acceso. En la Etapa 5 el POST del formulario pasa a manejarlo
 * Spring Security y estas rutas quedan como paginas publicas.
 */
@Controller
public class AuthViewController {

  @GetMapping("/ingresar")
  public String ingresar() {
    return "auth/ingresar";
  }

  @GetMapping("/registro")
  public String registro() {
    return "auth/registro";
  }
}
