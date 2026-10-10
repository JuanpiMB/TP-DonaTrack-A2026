package ar.edu.utn.frba.dds.webclient.controllers.donante;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionDonanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.EstadoDonacionVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.donante.DonacionesDonanteService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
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
        // aca lo que haya elegido el ususario/donante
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
        } catch(ServicioException | NullPointerException e){
            model.addAttribute("categorias", List.of());
            model.addAttribute("tarjetas", List.of());
            model.addAttribute("mensaje", "No pudimos cargar tus donaciones");
            model.addAttribute("tipoMensaje", "error");
        }
        return "donante/donaciones";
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
