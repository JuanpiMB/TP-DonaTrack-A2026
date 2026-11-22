package ar.edu.utn.frba.dds.webclient.controllers.admin;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.ResultadoMatchmakingDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.TarjetaDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.DonacionNuevaForm;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.DonanteOpcionVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.admin.DonacionNuevaAdminService;
import ar.edu.utn.frba.dds.webclient.services.admin.DonacionesAdminService;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class DonacionesViewController {
    private static final Logger log = LoggerFactory.getLogger(DonacionesViewController.class);

    private final DonacionesAdminService donacionesAdminService;
    private final DonacionNuevaAdminService donacionNuevaAdminService;

    public DonacionesViewController(DonacionesAdminService donacionesAdminService,
                                    DonacionNuevaAdminService donacionNuevaAdminService){
        this.donacionesAdminService = donacionesAdminService;
        this.donacionNuevaAdminService = donacionNuevaAdminService;
    }

    @GetMapping("/donaciones")
    public String donaciones(Model model) {
        try {
            List<TarjetaDonacionVista> tarjetas = donacionesAdminService.tarjetas();
            model.addAttribute("tarjetas", tarjetas);
            model.addAttribute("pendientes", donacionesAdminService.pendientes());
            log.info("evento=donaciones_listadas resultado=ok cantidad={}", tarjetas.size());
        } catch (ServicioException e) {
            log.warn("evento=donaciones_listadas resultado=error tipo={}",
                    e.getClass().getSimpleName());
            model.addAttribute("mensaje", "No pudimos cargar las donaciones");
            model.addAttribute("detalleMensaje",
                    "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.");
            model.addAttribute("tipoMensaje", "error");
        }
        return "administrador/donaciones";
    }

    @PostMapping("/donaciones/matchmaking")
    public String ejecutarMatchmaking(RedirectAttributes redirect) {
        try {
            ResultadoMatchmakingDTO resultado = donacionesAdminService.ejecutarMatchmaking();
            if (resultado.getProcesadas() == 0) {
                avisar(redirect, "No hay donaciones para rankear",
                        "No quedan donaciones en depósito sin entidad asignada.", "info");
            } else {
                avisar(redirect, "Ranking calculado",
                        resultado.getGeneradas() + " de " + resultado.getProcesadas()
                                + " donación(es) tienen entidades candidatas. Las demás esperan una necesidad compatible.",
                        "exito");
            }
        } catch (ServicioException e) {
            avisar(redirect, "No pudimos calcular el ranking",
                    "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.", "error");
        }
        return "redirect:/admin/donaciones";
    }

    @PostMapping("/donaciones/pendientes/{idPendiente}/aceptar")
    public String aceptarPendiente(@PathVariable UUID idPendiente, RedirectAttributes redirect) {
        try {
            donacionesAdminService.aceptarPendiente(idPendiente);
            avisar(redirect, "Donación recibida",
                    "Ya está en depósito. El sistema la separó por subcategoría.", "exito");
        } catch (ServicioException e) {
            avisar(redirect, "No pudimos registrar la recepción", detallePendiente(e), "error");
        }
        return "redirect:/admin/donaciones";
    }

    @PostMapping("/donaciones/pendientes/{idPendiente}/rechazar")
    public String rechazarPendiente(@PathVariable UUID idPendiente, RedirectAttributes redirect) {
        try {
            donacionesAdminService.rechazarPendiente(idPendiente);
            avisar(redirect, "Donación rechazada", null, "exito");
        } catch (ServicioException e) {
            avisar(redirect, "No pudimos rechazar la donación", detallePendiente(e), "error");
        }
        return "redirect:/admin/donaciones";
    }

    @PostMapping("/donaciones/propuestas/{idPropuesta}/asignar")
    public String asignarEntidad(@PathVariable UUID idPropuesta,
                                 @RequestParam(required = false) UUID idEntidad,
                                 RedirectAttributes redirect) {
        try {
            donacionesAdminService.asignarEntidad(idPropuesta, idEntidad);
            avisar(redirect, "Entidad asignada", null, "exito");
        } catch (ValidacionException e) {
            avisar(redirect, "No se pudo asignar", primerError(e), "error");
        } catch (ServicioException e) {
            avisar(redirect, "No pudimos asignar la entidad", switch (estadoHttp(e)) {
                case 400 -> "La entidad elegida no puede recibirla. Revisá que tenga representantes cargados.";
                case 409 -> "Esta donación ya tenía una entidad asignada.";
                default -> "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.";
            }, "error");
        }
        return "redirect:/admin/donaciones";
    }

    @PostMapping("/donaciones/{idResultante}/estado")
    public String cambiarEstado(@PathVariable UUID idResultante,
                                @RequestParam(required = false) String estado,
                                @RequestParam(required = false) String motivo,
                                RedirectAttributes redirect) {
        try {
            donacionesAdminService.cambiarEstado(idResultante, estado, motivo);
            avisar(redirect, "Estado actualizado", null, "exito");
        } catch (ValidacionException e) {
            avisar(redirect, "No se pudo cambiar el estado", primerError(e), "error");
        } catch (ServicioException e) {
            avisar(redirect, "No pudimos cambiar el estado", switch (estadoHttp(e)) {
                case 409 -> "Ese cambio de estado ya no está permitido. Recargá la página.";
                default -> "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.";
            }, "error");
        }
        return "redirect:/admin/donaciones";
    }

    @GetMapping("/donaciones/nueva")
    public String donacionNueva(@RequestParam(required = false) String donante,
                                @RequestParam(required = false) String buscar,
                                @RequestParam(defaultValue = "0") int pagina,
                                Model model, RedirectAttributes redirect) {
        if (donante == null) {
            return elegirDonante(buscar, pagina, model);
        }

        UUID idDonante = uuid(donante);
        // Si volvemos de un POST con errores, el formulario y los errores llegan como flash
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new DonacionNuevaForm());
        }
        if (!model.containsAttribute("errores")) {
            model.addAttribute("errores", Map.of());
        }
        try {
            Optional<DonanteOpcionVista> elegido = idDonante == null
                    ? Optional.empty()
                    : donacionNuevaAdminService.donante(idDonante);
            if (elegido.isEmpty()) {
                avisar(redirect, "No encontramos a ese donante", "Buscalo de nuevo en la lista.", "error");
                return "redirect:/admin/donaciones/nueva";
            }
            model.addAttribute("donante", elegido.get());
            model.addAttribute("categorias", donacionNuevaAdminService.categorias());
        } catch (ServicioException e) {
            avisar(redirect, "No pudimos cargar el donante y las categorías",
                    "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.", "error");
            return "redirect:/admin/donaciones/nueva";
        }
        return "administrador/donacion-nueva";
    }

    private String elegirDonante(String buscar, int pagina, Model model) {
        try {
            model.addAttribute("busqueda", donacionNuevaAdminService.buscarDonantes(buscar, pagina));
        } catch (ServicioException e) {
            model.addAttribute("mensaje", "No pudimos cargar los donantes");
            model.addAttribute("detalleMensaje",
                    "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.");
            model.addAttribute("tipoMensaje", "error");
        }
        return "administrador/donacion-elegir-donante";
    }

    @PostMapping("/donaciones/nueva")
    public String registrarDonacion(@ModelAttribute("form") DonacionNuevaForm form,
                                    RedirectAttributes redirect) {
        try {
            donacionNuevaAdminService.registrar(form);
            avisar(redirect, "Donación registrada",
                    "El sistema la separó por subcategoría. Ya la podés asignar desde acá.", "exito");
            return "redirect:/admin/donaciones";
        } catch (ValidacionException e) {
            redirect.addFlashAttribute("form", sinFotos(form));
            redirect.addFlashAttribute("errores", e.getErrores());
            avisar(redirect, "Revisá los datos marcados", null, "error");
        } catch (ServicioException e) {
            redirect.addFlashAttribute("form", sinFotos(form));
            avisar(redirect, "No pudimos registrar la donación", switch (estadoHttp(e)) {
                case 404 -> "No encontramos al donante elegido. Recargá la página.";
                case 400 -> "El servicio rechazó los datos. Revisá los bienes cargados.";
                case 503 -> "No pudimos guardar la foto. Probá de nuevo en unos minutos.";
                default -> "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.";
            }, "error");
        }
        if (form.getDonanteId() != null) {
            redirect.addAttribute("donante", form.getDonanteId());
        }
        return "redirect:/admin/donaciones/nueva";
    }

    // El archivo subido no sobrevive al redirect: no se guarda en la sesión
    private static DonacionNuevaForm sinFotos(DonacionNuevaForm form) {
        form.getBienes().stream().filter(Objects::nonNull).forEach(bien -> bien.setFoto(null));
        return form;
    }

    private void avisar(RedirectAttributes redirect, String mensaje, String detalle, String tipo) {
        redirect.addFlashAttribute("mensaje", mensaje);
        redirect.addFlashAttribute("detalleMensaje", detalle);
        redirect.addFlashAttribute("tipoMensaje", tipo);
    }

    private static String detallePendiente(ServicioException e) {
        return estadoHttp(e) == 404
                ? "Esa donación ya no está pendiente. Recargá la página."
                : "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.";
    }

    private static UUID uuid(String valor) {
        try {
            return UUID.fromString(valor.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String primerError(ValidacionException e) {
        return e.getErrores().values().iterator().next();
    }

    private static int estadoHttp(ServicioException e) {
        return e.getCause() instanceof WebClientResponseException respuesta
                ? respuesta.getStatusCode().value()
                : 0;
    }
}
