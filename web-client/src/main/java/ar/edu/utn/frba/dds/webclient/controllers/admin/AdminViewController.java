package ar.edu.utn.frba.dds.webclient.controllers.admin;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.PerfilService;
import ar.edu.utn.frba.dds.webclient.services.admin.PanelGeneralAdminService;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminViewController {

  private final PanelGeneralAdminService panelGeneralAdminService;
  private final PerfilService perfilService;

  @GetMapping
  public String dashboard(Model model) {
    try {
      model.addAttribute("metricas", panelGeneralAdminService.metricas());
    } catch (ServicioException e) {
      model.addAttribute("mensaje", "No pudimos cargar las métricas");
      model.addAttribute("detalleMensaje",
          "Algún servicio no está respondiendo. Probá de nuevo en unos minutos.");
      model.addAttribute("tipoMensaje", "error");
    }
    try {
      model.addAttribute("topDonantes", panelGeneralAdminService.topDonantes());
    } catch (ServicioException e) {
      model.addAttribute("rankingNoDisponible", true);
    }
    return "administrador/dashboard";
  }

  @GetMapping("/perfil")
  public String perfil(Model model) {
    if (!model.containsAttribute("erroresPerfil")) {
      model.addAttribute("erroresPerfil", Map.of());
    }
    return "administrador/perfil";
  }

  @PostMapping("/perfil")
  public String guardarPerfil(@RequestParam(required = false) String nombre, HttpSession sesion,
                              RedirectAttributes redirect) {
    try {
      sesion.setAttribute("nombre", perfilService.actualizarNombre(nombre));
      redirect.addFlashAttribute("mensaje", "Guardamos tus datos");
      redirect.addFlashAttribute("tipoMensaje", "exito");
    } catch (ValidacionException e) {
      redirect.addFlashAttribute("nombreEnviado", nombre);
      redirect.addFlashAttribute("erroresPerfil", e.getErrores());
    } catch (ServicioException e) {
      redirect.addFlashAttribute("nombreEnviado", nombre);
      redirect.addFlashAttribute("mensaje", "No pudimos guardar tus datos");
      redirect.addFlashAttribute("detalleMensaje",
          "El servicio de autenticación no está respondiendo. Probá de nuevo en unos minutos.");
      redirect.addFlashAttribute("tipoMensaje", "error");
    }
    return "redirect:/admin/perfil";
  }
}
