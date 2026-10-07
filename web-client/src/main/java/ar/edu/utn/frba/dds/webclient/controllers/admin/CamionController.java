package ar.edu.utn.frba.dds.webclient.controllers.admin;

import ar.edu.utn.frba.dds.webclient.dto.logistica.CamionDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.admin.CamionService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/camiones")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class CamionController {

  private final CamionService camionService;

  @GetMapping
  public String camiones(Model model) {
    try {
      model.addAttribute("camiones", camionService.obtenerTodosLosCamiones());
    } catch (ServicioException e) {
      model.addAttribute("mensaje", "No pudimos cargar los camiones");
      model.addAttribute("detalleMensaje",
          "El servicio de logística no está respondiendo. Probá de nuevo en unos minutos.");
      model.addAttribute("tipoMensaje", "error");
    }
    return "administrador/camiones";
  }

  @PostMapping("/crear")
  public String crearCamion(@ModelAttribute("camion") CamionDTO camion,
                            RedirectAttributes redirect) {
    try {
      camionService.crearCamion(camion);
      avisar(redirect, "Camión agregado", "exito");
      return "redirect:/admin/camiones";
    } catch (ValidacionException e) {
      return reabrirConErrores(redirect, "modal-alta-camion", camion, e);
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos guardar el camión", "error");
      return "redirect:/admin/camiones";
    }
  }

  @PostMapping("/{idCamion}/actualizar")
  public String actualizarCamion(@PathVariable UUID idCamion,
                                 @ModelAttribute("camion") CamionDTO camion,
                                 RedirectAttributes redirect) {
    try {
      camionService.actualizarCamion(idCamion, camion);
      avisar(redirect, "Cambios guardados", "exito");
      return "redirect:/admin/camiones";
    } catch (ValidacionException e) {
      return reabrirConErrores(redirect, "modal-editar-" + idCamion, camion, e);
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos guardar los cambios", "error");
      return "redirect:/admin/camiones";
    }
  }

  @PostMapping("/{idCamion}/eliminar")
  public String darDeBajaCamion(@PathVariable UUID idCamion, RedirectAttributes redirect) {
    try {
      camionService.darDeBaja(idCamion);
      avisar(redirect, "Camión dado de baja", "exito");
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos dar de baja el camión", "error");
    }
    return "redirect:/admin/camiones";
  }

  private String reabrirConErrores(RedirectAttributes redirect, String modal, CamionDTO camion,
                                   ValidacionException e) {
    redirect.addFlashAttribute("modalConErrores", modal);
    redirect.addFlashAttribute("camionConErrores", camion);
    redirect.addFlashAttribute("errores", e.getErrores());
    return "redirect:/admin/camiones#" + modal;
  }

  private void avisar(RedirectAttributes redirect, String mensaje, String tipo) {
    redirect.addFlashAttribute("mensaje", mensaje);
    redirect.addFlashAttribute("tipoMensaje", tipo);
  }
}
