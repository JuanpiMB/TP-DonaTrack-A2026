package ar.edu.utn.frba.dds.webclient.controllers.auth;

import ar.edu.utn.frba.dds.webclient.dto.autenticacion.RestablecimientoClaveForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.auth.RecuperacionClaveService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class RecuperacionClaveController {

  private final RecuperacionClaveService recuperacionClaveService;

  @GetMapping("/recuperar-clave")
  public String pedido(Model model) {
    if (!model.containsAttribute("errores")) {
      model.addAttribute("errores", Map.of());
    }
    return "auth/recuperar-clave";
  }

  @PostMapping("/recuperar-clave")
  public String pedir(@RequestParam(required = false) String correo,
                      RedirectAttributes redirect) {
    try {
      recuperacionClaveService.pedir(correo);
    } catch (ValidacionException e) {
      return volverAlPedido(redirect, correo, e.getErrores());
    } catch (ServicioException e) {
      return volverAlPedido(redirect, correo,
          Map.of("servicio", "No pudimos procesar el pedido. Probá de nuevo en unos minutos."));
    }
    redirect.addFlashAttribute("correoEnviado", correo.trim());
    return "redirect:/recuperar-clave";
  }

  @GetMapping("/restablecer-clave")
  public String formulario(@RequestParam(required = false) String token, Model model) {
    if (token == null || token.isBlank()) {
      return "redirect:/recuperar-clave";
    }
    model.addAttribute("token", token);
    if (!model.containsAttribute("errores")) {
      model.addAttribute("errores", Map.of());
    }
    return "auth/restablecer-clave";
  }

  @PostMapping("/restablecer-clave")
  public String restablecer(@ModelAttribute RestablecimientoClaveForm form,
                            RedirectAttributes redirect) {
    try {
      recuperacionClaveService.restablecer(form);
    } catch (ValidacionException e) {
      if (e.getErrores().containsKey(RecuperacionClaveService.ENLACE_VENCIDO)) {
        return "redirect:/recuperar-clave?vencido";
      }
      return volverAlFormulario(redirect, form.getToken(), e.getErrores());
    } catch (ServicioException e) {
      return volverAlFormulario(redirect, form.getToken(), Map.of("servicio",
          "No pudimos cambiar la contraseña. Probá de nuevo en unos minutos."));
    }
    return "redirect:/login?restablecida";
  }

  private static String volverAlPedido(RedirectAttributes redirect, String correo,
                                       Map<String, String> errores) {
    redirect.addFlashAttribute("errores", errores);
    redirect.addFlashAttribute("correo", correo);
    return "redirect:/recuperar-clave";
  }

  private static String volverAlFormulario(RedirectAttributes redirect, String token,
                                           Map<String, String> errores) {
    redirect.addFlashAttribute("errores", errores);
    redirect.addAttribute("token", token);
    return "redirect:/restablecer-clave";
  }
}
