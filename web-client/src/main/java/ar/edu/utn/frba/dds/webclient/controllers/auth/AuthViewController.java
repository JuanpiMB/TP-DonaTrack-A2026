package ar.edu.utn.frba.dds.webclient.controllers.auth;

import ar.edu.utn.frba.dds.webclient.config.ClaveTemporalInterceptor;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.CambioClaveForm;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.RegistroForm;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.RegistroGoogle;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.TokensDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.OrganizacionEntidadService;
import ar.edu.utn.frba.dds.webclient.services.auth.AutenticacionApiService;
import ar.edu.utn.frba.dds.webclient.services.auth.CuentaService;
import ar.edu.utn.frba.dds.webclient.services.auth.RegistroService;
import ar.edu.utn.frba.dds.webclient.services.auth.SesionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.UUID;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthViewController {

  private final RegistroService registroService;
  private final OrganizacionEntidadService organizacionEntidadService;
  private final CuentaService cuentaService;
  private final AutenticacionApiService autenticacionApiService;
  private final SesionService sesionService;
  private final AuthenticationManager authManager;
  private final SecurityContextRepository contextos = new HttpSessionSecurityContextRepository();

  @GetMapping("/login")
  public String ingresar(Authentication autenticacion, HttpSession sesion) {
    if (autenticacion != null) {
      return "redirect:" + inicioDelRol((String) sesion.getAttribute("rol"));
    }
    return "auth/ingresar";
  }

  @GetMapping("/panel")
  @PreAuthorize("isAuthenticated()")
  public String panel(HttpSession sesion) {
    return "redirect:" + inicioDelRol((String) sesion.getAttribute("rol"));
  }

  @GetMapping("/registro")
  public String registro(Model model, HttpSession sesion, Authentication autenticacion,
                         @RequestParam(name = "sin-google", required = false) String sinGoogle) {
    if (autenticacion != null) {
      return "redirect:" + inicioDelRol((String) sesion.getAttribute("rol"));
    }
    if (sinGoogle != null) {
      sesion.removeAttribute(RegistroGoogle.EN_SESION);
      return "redirect:/registro";
    }
    RegistroGoogle google = registroGoogle(sesion);
    if (!model.containsAttribute("registro")) {
      RegistroForm registro = new RegistroForm();
      if (google != null) {
        registro.setHumanaNombre(google.nombre());
        registro.setHumanaApellido(google.apellido());
      }
      model.addAttribute("registro", registro);
    }
    if (!model.containsAttribute("errores")) {
      model.addAttribute("errores", Map.of());
    }
    if (google != null) {
      model.addAttribute("correoGoogle", google.correo());
    }
    return "auth/registro";
  }

  @PostMapping("/registro")
  public String registrar(@ModelAttribute("registro") RegistroForm registro, HttpSession sesion,
                          RedirectAttributes redirect, HttpServletRequest request,
                          HttpServletResponse response) {
    String tipoCuenta = registro.getTipoCuenta();
    boolean entidad = "entidad".equals(tipoCuenta);
    if (!entidad && !"humana".equals(tipoCuenta) && !"juridica".equals(tipoCuenta)) {
      return "redirect:/registro";
    }
    RegistroGoogle google = registroGoogle(sesion);
    if (google != null) {
      registro.setCorreo(google.correo());
    }
    String idTokenGoogle = google != null ? google.idToken() : null;
    try {
      if (entidad) {
        registroService.registrarEntidad(registro, idTokenGoogle);
      } else {
        registroService.registrarDonante(registro, idTokenGoogle);
      }
    } catch (ValidacionException e) {
      if (e.getErrores().containsKey("google")) {
        sesion.removeAttribute(RegistroGoogle.EN_SESION);
      }
      return volverConErrores(redirect, registro, e.getErrores());
    } catch (ServicioException e) {
      return volverConErrores(redirect, registro,
          Map.of("servicio", "No pudimos crear la cuenta."));
    }
    sesion.removeAttribute(RegistroGoogle.EN_SESION);
    try {
      if (google != null) {
        iniciarSesionConGoogle(google, request, response);
      } else {
        iniciarSesion(registro, request, response);
      }
    } catch (AuthenticationException | ServicioException e) {
      return "redirect:/login";
    }
    if (entidad && !guardarRepresentante(registro, sesion)) {
      avisar(redirect, "Creamos tu cuenta, pero no pudimos guardar a la persona representante. "
          + "Cargala acá para empezar a recibir donaciones.", "error");
      return "redirect:/entidad/organizacion";
    }
    return entidad ? "redirect:/entidad" : "redirect:/donante";
  }

  private boolean guardarRepresentante(RegistroForm registro, HttpSession sesion) {
    Object idEntidad = sesion.getAttribute("idDominio");
    if (idEntidad == null) {
      return false;
    }
    try {
      organizacionEntidadService.agregar(UUID.fromString(idEntidad.toString()),
          registroService.representanteDe(registro));
      return true;
    } catch (ServicioException | ValidacionException e) {
      return false;
    }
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
    sesion.setAttribute(SesionService.DEBE_CAMBIAR_CLAVE, false);
    avisar(redirect, "Cambiaste tu contraseña.", "exito");
    return "redirect:" + perfil;
  }

  @GetMapping(ClaveTemporalInterceptor.PAGINA)
  @PreAuthorize("isAuthenticated()")
  public String claveTemporal(Model model, HttpSession sesion) {
    if (!Boolean.TRUE.equals(sesion.getAttribute(SesionService.DEBE_CAMBIAR_CLAVE))) {
      return "redirect:" + inicioDelRol((String) sesion.getAttribute("rol"));
    }
    if (!model.containsAttribute("errores")) {
      model.addAttribute("errores", Map.of());
    }
    return "auth/clave-temporal";
  }

  @PostMapping(ClaveTemporalInterceptor.PAGINA)
  @PreAuthorize("isAuthenticated()")
  public String elegirClave(@ModelAttribute CambioClaveForm cambio, HttpSession sesion,
                            RedirectAttributes redirect) {
    try {
      cuentaService.cambiarClave(cambio);
    } catch (ValidacionException e) {
      redirect.addFlashAttribute("errores", e.getErrores());
      return "redirect:" + ClaveTemporalInterceptor.PAGINA;
    } catch (ServicioException e) {
      redirect.addFlashAttribute("errores",
          Map.of("servicio", "No pudimos cambiar la contraseña. Probá de nuevo en unos minutos."));
      return "redirect:" + ClaveTemporalInterceptor.PAGINA;
    }
    sesion.setAttribute(SesionService.DEBE_CAMBIAR_CLAVE, false);
    avisar(redirect, "Listo, ya tenés tu contraseña.", "exito");
    return "redirect:" + inicioDelRol((String) sesion.getAttribute("rol"));
  }

  private void iniciarSesion(RegistroForm registro, HttpServletRequest request,
                             HttpServletResponse response) {
    Authentication autenticacion = authManager.authenticate(
        UsernamePasswordAuthenticationToken.unauthenticated(
            registro.getCorreo().trim(), registro.getClave()));
    request.changeSessionId();
    guardarSesion(autenticacion, request, response);
  }

  private void iniciarSesionConGoogle(RegistroGoogle google, HttpServletRequest request,
                                      HttpServletResponse response) {
    TokensDTO tokens = autenticacionApiService.ingresarConGoogle(google.idToken());
    request.changeSessionId();
    guardarSesion(sesionService.abrir(tokens, google.correo(), SesionService.PROVEEDOR_GOOGLE),
        request, response);
  }

  private void guardarSesion(Authentication autenticacion, HttpServletRequest request,
                             HttpServletResponse response) {
    SecurityContext contexto = SecurityContextHolder.createEmptyContext();
    contexto.setAuthentication(autenticacion);
    SecurityContextHolder.setContext(contexto);
    contextos.saveContext(contexto, request, response);
  }

  private static RegistroGoogle registroGoogle(HttpSession sesion) {
    return (RegistroGoogle) sesion.getAttribute(RegistroGoogle.EN_SESION);
  }

  private String volverConErrores(RedirectAttributes redirect, RegistroForm registro,
                                  Map<String, String> errores) {
    registro.setClave(null);
    registro.setClaveRepetida(null);
    redirect.addFlashAttribute("registro", registro);
    redirect.addFlashAttribute("errores", errores);
    return "redirect:/registro";
  }

  private static String inicioDelRol(String rol) {
    return switch (String.valueOf(rol)) {
      case "ADMIN" -> "/admin";
      case "ENTIDAD" -> "/entidad";
      default -> "/donante";
    };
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
