package ar.edu.utn.frba.dds.webclient.controllers.publico;

import ar.edu.utn.frba.dds.webclient.dto.EntregaRecibidaDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.EntregasPublicasApiService;
import ar.edu.utn.frba.dds.webclient.services.GaleriaPublicaService;
import ar.edu.utn.frba.dds.webclient.services.ImpactoService;
import ar.edu.utn.frba.dds.webclient.services.MapaEntregasService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class PublicoController {

  private final EntregasPublicasApiService entregasPublicasApiService;
  private final MapaEntregasService mapaEntregasService;
  private final ImpactoService impactoService;
  private final GaleriaPublicaService galeriaPublicaService;

  @GetMapping("/")
  public String landing(Model model) {
    List<EntregaRecibidaDTO> entregas = List.of();
    boolean conError = false;
    try {
      entregas = entregasPublicasApiService.obtenerEntregasRecibidas();
    } catch (ServicioException e) {
      conError = true;
      model.addAttribute("mapaConError", true);
    }
    model.addAttribute("entidadesEnMapa", mapaEntregasService.entidadesConEntregas(entregas));
    model.addAttribute("impacto", impactoService.resumir(entregas, conError));
    return "publico/index";
  }

  @GetMapping("/galeria")
  public String galeria(Model model) {
    List<EntregaRecibidaDTO> entregas = List.of();
    try {
      entregas = entregasPublicasApiService.obtenerEntregasRecibidas();
    } catch (ServicioException e) {
      model.addAttribute("mensaje",
          "No pudimos cargar las donaciones entregadas. Intentá nuevamente.");
    }
    model.addAttribute("tarjetas", galeriaPublicaService.tarjetas(entregas));
    return "publico/galeria";
  }

  // TODO Etapa 9: pasa a ser /donacion-publica/{id} con el detalle real.
  @GetMapping("/donacion-publica")
  public String donacionPublica() {
    return "publico/donacion-publica";
  }

  @GetMapping("/legal/terminos")
  public String terminos() {
    return "legal/terminos";
  }

  @GetMapping("/legal/privacidad")
  public String privacidad() {
    return "legal/privacidad";
  }

  @GetMapping("/interno/estilos")
  public String styleguide() {
    return "interno/estilos";
  }
}
