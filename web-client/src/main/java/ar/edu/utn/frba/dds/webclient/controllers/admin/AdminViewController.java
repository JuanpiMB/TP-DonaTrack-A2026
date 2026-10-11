package ar.edu.utn.frba.dds.webclient.controllers.admin;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.admin.PanelGeneralAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminViewController {

  private final PanelGeneralAdminService panelGeneralAdminService;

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
  public String perfil() {
    return "administrador/perfil";
  }
}
