package ar.edu.utn.frba.dds.webclient.controllers;

import ar.edu.utn.frba.dds.webclient.dto.CambioClaveForm;
import ar.edu.utn.frba.dds.webclient.dto.RegistroForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.CuentaService;
import ar.edu.utn.frba.dds.webclient.services.RegistroService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthViewController {

  private final RegistroService registroService;
  private final CuentaService cuentaService;
  private final AuthenticationManager authManager;
  private final SecurityContextRepository contextos = new HttpSessionSecurityContextRepository();

  @GetMapping("/login")
  public String ingresar() {
    return "auth/ingresar";
  }

  @GetMapping("/registro")
  public String registro(Model model) {
    if (!model.containsAttribute("registro")) {
      model.addAttribute("registro", new RegistroForm());
    }
    if (!model.containsAttribute("errores")) {
      model.addAttribute("errores", Map.of());
    }
    return "auth/registro";
  }

  @PostMapping("/registro")
  public String registrar(@ModelAttribute("registro") RegistroForm registro,
                          RedirectAttributes redirect, HttpServletRequest request,
                          HttpServletResponse response) {
    String tipoCuenta = registro.getTipoCuenta();
    boolean entidad = "entidad".equals(tipoCuenta);
    if (!entidad && !"humana".equals(tipoCuenta) && !"juridica".equals(tipoCuenta)) {
      return "redirect:/registro";
    }
    try {
      if (entidad) {
        registroService.registrarEntidad(registro);
      } else {
        registroService.registrarDonante(registro);
      }
    } catch (ValidacionException e) {
      return volverConErrores(redirect, registro, e.getErrores());
    } catch (ServicioException e) {
      return volverConErrores(redirect, registro,
          Map.of("servicio", "No pudimos crear la cuenta."));
    }
    try {
      iniciarSesion(registro, request, response);
    } catch (AuthenticationException e) {
      return "redirect:/login";
    }
    return entidad ? "redirect:/entidad" : "redirect:/donante";
  }

  @PostMapping("/cuenta/clave")
  @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE', 'ENTIDAD')")
  public String cambiarClave(@ModelAttribute CambioClaveForm cambio, HttpSession sesion,
                             RedirectAttributes redirect) {
    String perfil = perfilDelRol((String) sesion.getAttribute("rol"));
    try {
      cuentaService.cambiarClave(cambio);
    } catch (ValidacionException e) {
      redirect.addFlashAttribute("errores", e.getErrores());
      return "redirect:" + perfil + "#titulo_clave";
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos cambiar la contraseña. Probá de nuevo en unos minutos.",
          "error");
      return "redirect:" + perfil;
    }
    avisar(redirect, "Cambiaste tu contraseña.", "exito");
    return "redirect:" + perfil;
  }

  private void iniciarSesion(RegistroForm registro, HttpServletRequest request,
                             HttpServletResponse response) {
    Authentication autenticacion = authManager.authenticate(
        UsernamePasswordAuthenticationToken.unauthenticated(
            registro.getCorreo().trim(), registro.getClave()));
    request.changeSessionId();
    SecurityContext contexto = SecurityContextHolder.createEmptyContext();
    contexto.setAuthentication(autenticacion);
    SecurityContextHolder.setContext(contexto);
    contextos.saveContext(contexto, request, response);
  }

  private String volverConErrores(RedirectAttributes redirect, RegistroForm registro,
                                  Map<String, String> errores) {
    registro.setClave(null);
    registro.setClaveRepetida(null);
    redirect.addFlashAttribute("registro", registro);
    redirect.addFlashAttribute("errores", errores);
    return "redirect:/registro";
  }

  private static String perfilDelRol(String rol) {
    return switch (rol) {
      case "ADMIN" -> "/admin/perfil";
      case "ENTIDAD" -> "/entidad/perfil";
      default -> "/donante/perfil";
    };
  }

  private static void avisar(RedirectAttributes redirect, String mensaje, String tipo) {
    redirect.addFlashAttribute("mensaje", mensaje);
    redirect.addFlashAttribute("tipoMensaje", tipo);
  }
}
