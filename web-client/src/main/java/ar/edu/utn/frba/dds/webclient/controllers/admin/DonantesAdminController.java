package ar.edu.utn.frba.dds.webclient.controllers.admin;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.EstadoImportacionDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.DonanteNuevoForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.admin.DonanteNuevoAdminService;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/donantes")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class DonantesAdminController {

  private final DonanteNuevoAdminService donanteNuevoAdminService;

  @GetMapping("/nuevo")
  public String donanteNuevo(Model model) {
    if (!model.containsAttribute("form")) {
      model.addAttribute("form", new DonanteNuevoForm());
    }
    if (!model.containsAttribute("errores")) {
      model.addAttribute("errores", Map.of());
    }
    return "administrador/donante-nuevo";
  }

  @PostMapping("/nuevo")
  public String registrarDonante(@ModelAttribute("form") DonanteNuevoForm form,
                                 RedirectAttributes redirect) {
    try {
      UUID idDonante = donanteNuevoAdminService.registrar(form);
      avisar(redirect, "Donante registrado",
          "Le enviamos un correo con su contraseña temporal para ingresar. Ya podés cargarle una donación.",
          "exito");
      redirect.addAttribute("donante", idDonante);
      return "redirect:/admin/donaciones/nueva";
    } catch (ValidacionException e) {
      redirect.addFlashAttribute("form", form);
      redirect.addFlashAttribute("errores", e.getErrores());
      avisar(redirect, "Revisá los datos marcados", null, "error");
    } catch (ServicioException e) {
      redirect.addFlashAttribute("form", form);
      avisar(redirect, "No pudimos registrar al donante", switch (estadoHttp(e)) {
        case 400 -> "El servicio rechazó los datos. Revisá que estén completos.";
        case 502 -> "No se pudo crear su cuenta para ingresar. Probá de nuevo en unos minutos.";
        default -> "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.";
      }, "error");
    }
    return "redirect:/admin/donantes/nuevo";
  }

  @GetMapping("/importar")
  public String donantesImportar(Model model) {
    if (!model.containsAttribute("errores")) {
      model.addAttribute("errores", Map.of());
    }
    try {
      model.addAttribute("cuentasPendientes", donanteNuevoAdminService.cuentasPendientes());
    } catch (ServicioException e) {
      model.addAttribute("cuentasPendientes", 0);
    }
    try {
      model.addAttribute("importacion", donanteNuevoAdminService.importacionActual().orElse(null));
    } catch (ServicioException e) {
      model.addAttribute("importacion", null);
    }
    return "administrador/donantes-importar";
  }

  @GetMapping("/importacion/estado")
  @ResponseBody
  public ResponseEntity<EstadoImportacionDTO> estadoImportacion() {
    return donanteNuevoAdminService.importacionActual()
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.noContent().build());
  }

  @PostMapping("/importar/cuentas-pendientes")
  public String crearCuentasPendientes(RedirectAttributes redirect) {
    try {
      redirect.addFlashAttribute("resultadoCuentas", donanteNuevoAdminService.crearCuentasPendientes());
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos crear las cuentas",
          "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.", "error");
    }
    return "redirect:/admin/donantes/importar";
  }

  @PostMapping("/importar")
  public String importarDonantes(@RequestParam(name = "archivo", required = false) MultipartFile archivo,
                                 RedirectAttributes redirect) {
    try {
      donanteNuevoAdminService.importar(archivo);
      avisar(redirect, "Empezamos a importar el archivo",
          "Podés seguir usando el panel mientras tanto: el avance se ve arriba de cada página.", "info");
    } catch (ValidacionException e) {
      redirect.addFlashAttribute("errores", e.getErrores());
    } catch (ServicioException e) {
      avisar(redirect, "No pudimos importar el archivo", estadoHttp(e) == 400
          ? "El servicio no pudo leer el archivo. Revisá que sea un CSV con el formato de abajo."
          : "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.", "error");
    }
    return "redirect:/admin/donantes/importar";
  }

  private void avisar(RedirectAttributes redirect, String mensaje, String detalle, String tipo) {
    redirect.addFlashAttribute("mensaje", mensaje);
    redirect.addFlashAttribute("detalleMensaje", detalle);
    redirect.addFlashAttribute("tipoMensaje", tipo);
  }

  private static int estadoHttp(ServicioException e) {
    return e.getCause() instanceof WebClientResponseException respuesta
        ? respuesta.getStatusCode().value()
        : 0;
  }
}
