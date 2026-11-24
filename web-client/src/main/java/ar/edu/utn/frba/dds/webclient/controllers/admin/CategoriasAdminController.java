package ar.edu.utn.frba.dds.webclient.controllers.admin;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.CatalogoService;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categorias")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class CategoriasAdminController {

  private static final int LARGO_MAXIMO = 100;
  private static final String MODAL_CATEGORIA = "modal-nueva-categoria";

  private final CatalogoService catalogoService;
  private final DonacionesApiService donacionesApiService;

  @GetMapping
  public String categorias(Model model) {
    if (!model.containsAttribute("errores")) {
      model.addAttribute("errores", Map.of());
    }
    model.addAttribute("catalogo", catalogoService.armar());
    return "administrador/categorias";
  }

  @PostMapping
  public String crearCategoria(@RequestParam(required = false) String nombre,
                               RedirectAttributes redirect) {
    String limpio = limpiar(nombre);
    String error = validar(limpio, "la categoría");
    if (error == null) {
      try {
        donacionesApiService.crearCategoria(limpio);
        avisar(redirect, "Agregaste la categoría " + limpio,
            "Ahora podés sumarle subcategorías.", "exito");
        return "redirect:/admin/categorias";
      } catch (ServicioException e) {
        error = mensajeDeError(e, "Ya existe una categoría con ese nombre.");
      }
    }
    return volverAlModal(redirect, MODAL_CATEGORIA, limpio, error);
  }

  @PostMapping("/{idCategoria}/subcategorias")
  public String crearSubcategoria(@PathVariable UUID idCategoria,
                                  @RequestParam(required = false) String nombre,
                                  RedirectAttributes redirect) {
    String limpio = limpiar(nombre);
    String error = validar(limpio, "la subcategoría");
    if (error == null) {
      try {
        donacionesApiService.crearSubcategoria(idCategoria, limpio);
        avisar(redirect, "Agregaste la subcategoría " + limpio, null, "exito");
        return "redirect:/admin/categorias";
      } catch (ServicioException e) {
        error = mensajeDeError(e,
            "Ya existe una subcategoría con ese nombre, en esta o en otra categoría.");
      }
    }
    return volverAlModal(redirect, "modal-subcategoria-" + idCategoria, limpio, error);
  }

  private String volverAlModal(RedirectAttributes redirect, String modal, String nombre,
                               String error) {
    redirect.addFlashAttribute("modalConErrores", modal);
    redirect.addFlashAttribute("nombreConErrores", nombre);
    redirect.addFlashAttribute("errores", Map.of("nombre", error));
    return "redirect:/admin/categorias#" + modal;
  }

  private static String limpiar(String nombre) {
    return nombre == null ? "" : nombre.trim().replaceAll("\\s+", " ");
  }

  private static String validar(String nombre, String que) {
    if (nombre.isEmpty()) {
      return "Escribí el nombre de " + que + ".";
    }
    if (nombre.length() > LARGO_MAXIMO) {
      return "El nombre puede tener hasta " + LARGO_MAXIMO + " caracteres.";
    }
    return null;
  }

  private static String mensajeDeError(ServicioException e, String siYaExiste) {
    if (e.getCause() instanceof WebClientResponseException respuesta) {
      int estado = respuesta.getStatusCode().value();
      if (estado == 409) {
        return siYaExiste;
      }
      if (estado == 404) {
        return "Esa categoría ya no existe. Recargá la página.";
      }
    }
    return "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.";
  }

  private void avisar(RedirectAttributes redirect, String mensaje, String detalle, String tipo) {
    redirect.addFlashAttribute("mensaje", mensaje);
    redirect.addFlashAttribute("detalleMensaje", detalle);
    redirect.addFlashAttribute("tipoMensaje", tipo);
  }
}
