package ar.edu.utn.frba.dds.webclient.controllers.entidad;

import ar.edu.utn.frba.dds.webclient.dto.views.entidad.RepresentanteForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.OrganizacionEntidadService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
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
@RequestMapping("/entidad/organizacion")
@PreAuthorize("hasRole('ENTIDAD')")
@RequiredArgsConstructor
public class OrganizacionController {

  private static final String MODAL_ALTA = "modal-alta-representante";

  private final OrganizacionEntidadService organizacionEntidadService;

  @GetMapping
  public String organizacion(Model model, HttpSession sesion) {
    UUID idEntidad = idEntidad(sesion);

    if (!model.containsAttribute("errores")) {
      model.addAttribute("errores", Map.of());
    }
    model.addAttribute("formNuevo", new RepresentanteForm());
    try {
      model.addAttribute("entidad", organizacionEntidadService.organizacion(idEntidad));
    } catch (ServicioException e) {
      model.addAttribute("organizacionConError", true);
    }
    try {
      model.addAttribute("representantes", organizacionEntidadService.representantes(idEntidad));
    } catch (ServicioException e) {
      model.addAttribute("representantes", List.of());
      model.addAttribute("representantesConError", true);
    }
    return "entidad/organizacion";
  }

  @PostMapping("/representantes")
  public String agregarRepresentante(@ModelAttribute RepresentanteForm form, HttpSession sesion,
                                     RedirectAttributes redirect) {
    try {
      organizacionEntidadService.agregar(idEntidad(sesion), form);
      avisar(redirect, "Representante agregado", "exito");
    } catch (ValidacionException e) {
      return reabrirConErrores(redirect, MODAL_ALTA, form, e);
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos agregar al representante", "error");
    }
    return "redirect:/entidad/organizacion";
  }

  @PostMapping("/representantes/{idRepresentante}/actualizar")
  public String actualizarRepresentante(@PathVariable UUID idRepresentante,
                                        @ModelAttribute RepresentanteForm form,
                                        HttpSession sesion, RedirectAttributes redirect) {
    try {
      organizacionEntidadService.modificar(idEntidad(sesion), idRepresentante, form);
      avisar(redirect, "Cambios guardados", "exito");
    } catch (ValidacionException e) {
      return reabrirConErrores(redirect, "modal-editar-" + idRepresentante, form, e);
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos guardar los cambios", "error");
    }
    return "redirect:/entidad/organizacion";
  }

  @PostMapping("/representantes/{idRepresentante}/eliminar")
  public String eliminarRepresentante(@PathVariable UUID idRepresentante, HttpSession sesion,
                                      RedirectAttributes redirect) {
    try {
      organizacionEntidadService.eliminar(idEntidad(sesion), idRepresentante);
      avisar(redirect, "Representante eliminado", "exito");
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos eliminar al representante", "error");
    }
    return "redirect:/entidad/organizacion";
  }

  private static UUID idEntidad(HttpSession sesion) {
    return UUID.fromString((String) sesion.getAttribute("idDominio"));
  }

  private String reabrirConErrores(RedirectAttributes redirect, String modal,
                                   RepresentanteForm form, ValidacionException e) {
    redirect.addFlashAttribute("modalConErrores", modal);
    redirect.addFlashAttribute("formConErrores", form);
    redirect.addFlashAttribute("errores", e.getErrores());
    return "redirect:/entidad/organizacion#" + modal;
  }

  private void avisar(RedirectAttributes redirect, String mensaje, String tipo) {
    redirect.addFlashAttribute("mensaje", mensaje);
    redirect.addFlashAttribute("tipoMensaje", tipo);
  }
}
