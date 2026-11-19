package ar.edu.utn.frba.dds.webclient.controllers.donante;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionDonanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.donaciones.EstadoDonacionVista;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.registro.DonacionNuevaForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.donante.DonacionesDonanteService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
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

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Controller
@RequestMapping("/donante/donaciones")
@PreAuthorize("hasRole('DONANTE')")
@RequiredArgsConstructor
public class DonacionController {

    private final DonacionesDonanteService donacionesDonanteService;
    @GetMapping
    public String donaciones(@RequestParam(required = false) String estado,
                             @RequestParam(required = false) String bien,
                             Model model, HttpSession session){
        model.addAttribute("estados", EstadoDonacionVista.values());
        model.addAttribute("estadoElegido", estado);
        model.addAttribute("bienElegido", bien);
        model.addAttribute("hayFiltro", tieneTexto(estado) || tieneTexto(bien));

        try{
            UUID idDonante = UUID.fromString((String) session.getAttribute("idDominio"));
            List<DonacionDonanteDTO> todas = donacionesDonanteService.donacionesDe(idDonante);
            List<DonacionDonanteDTO> filtradas = donacionesDonanteService.filtrar(todas, estado, bien);

            model.addAttribute("categorias", donacionesDonanteService.categorias());
            model.addAttribute("tarjetas", donacionesDonanteService.tarjetas(filtradas));
            model.addAttribute("resumen", donacionesDonanteService.resumen(todas, filtradas));
            model.addAttribute("pendientes", donacionesDonanteService.pendientes());
        } catch(ServicioException | NullPointerException e){
            model.addAttribute("categorias", List.of());
            model.addAttribute("tarjetas", List.of());
            model.addAttribute("pendientes", List.of());
            model.addAttribute("mensaje", "No pudimos cargar tus donaciones");
            model.addAttribute("tipoMensaje", "error");
        }
        return "donante/donaciones";
    }

    @GetMapping("/nueva")
    public String donacionNueva(Model model){
        // Si volvemos de un POST con errores, el formulario y los errores llegan como flash
        if(!model.containsAttribute("form")){
            model.addAttribute("form", new DonacionNuevaForm());
        }
        if(!model.containsAttribute("errores")){
            model.addAttribute("errores", Map.of());
        }
        try{
            model.addAttribute("categorias", donacionesDonanteService.categorias());
        } catch(ServicioException e){
            model.addAttribute("categorias", List.of());
            model.addAttribute("mensaje", "No pudimos cargar las categorías");
            model.addAttribute("detalleMensaje",
                "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.");
            model.addAttribute("tipoMensaje", "error");
        }
        return "donante/donacion-nueva";
    }

    @PostMapping("/nueva")
    public String registrarDonacion(@ModelAttribute("form") DonacionNuevaForm form,
                                    HttpSession session, RedirectAttributes redirect){
        try{
            UUID idDonante = UUID.fromString((String) session.getAttribute("idDominio"));
            donacionesDonanteService.cargarPendiente(idDonante, form);
            redirect.addFlashAttribute("mensaje", "Donación cargada");
            redirect.addFlashAttribute("detalleMensaje",
                "Queda pendiente hasta que acerques los bienes al depósito y confirmen que los recibieron.");
            redirect.addFlashAttribute("tipoMensaje", "exito");
            return "redirect:/donante/donaciones";
        } catch(ValidacionException e){
            redirect.addFlashAttribute("form", sinFotos(form));
            redirect.addFlashAttribute("errores", e.getErrores());
            redirect.addFlashAttribute("mensaje", "Revisá los datos marcados");
            redirect.addFlashAttribute("tipoMensaje", "error");
        } catch(ServicioException | NullPointerException e){
            redirect.addFlashAttribute("form", sinFotos(form));
            redirect.addFlashAttribute("mensaje", "No pudimos cargar la donación");
            redirect.addFlashAttribute("detalleMensaje", e instanceof ServicioException servicio
                    && servicio.getCause() instanceof WebClientResponseException respuesta
                    && respuesta.getStatusCode().value() == 503
                ? "No pudimos guardar la foto. Probá de nuevo en unos minutos."
                : "El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.");
            redirect.addFlashAttribute("tipoMensaje", "error");
        }
        return "redirect:/donante/donaciones/nueva";
    }

    // El archivo subido no sobrevive al redirect: no se guarda en la sesión
    private static DonacionNuevaForm sinFotos(DonacionNuevaForm form) {
        form.getBienes().stream().filter(Objects::nonNull).forEach(bien -> bien.setFoto(null));
        return form;
    }

    @GetMapping("/{idResultante}")
    public String detalle(@PathVariable UUID idResultante, Model model, HttpSession session){
        try{
            UUID idDonante = UUID.fromString((String) session.getAttribute("idDominio"));
            donacionesDonanteService.detalle(idDonante, idResultante)
                .ifPresentOrElse(
                    detalle -> model.addAttribute("detalle", detalle),
                    () -> {
                        model.addAttribute("mensaje", "No encontramos esa donación");
                        model.addAttribute("tipoMensaje", "error");
                    });
        } catch(ServicioException | NullPointerException e){
            model.addAttribute("mensaje", "No pudimos cargar el detalle de la donación");
            model.addAttribute("tipoMensaje", "error");
        }
        return "donante/donacion-detalle";
    }

    private static boolean tieneTexto(String texto){
        return texto != null  && !texto.isBlank();
    }
}
