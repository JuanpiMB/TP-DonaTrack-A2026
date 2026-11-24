package ar.edu.utn.frba.dds.webclient.controllers.publico;

import ar.edu.utn.frba.dds.webclient.dto.EntregaRecibidaDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.CatalogoService;
import ar.edu.utn.frba.dds.webclient.services.EntregasPublicasApiService;
import ar.edu.utn.frba.dds.webclient.services.GaleriaService;
import ar.edu.utn.frba.dds.webclient.services.ImpactoService;
import ar.edu.utn.frba.dds.webclient.services.MapaEntregasService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class PublicoController {

  private final EntregasPublicasApiService entregasPublicasApiService;
  private final MapaEntregasService mapaEntregasService;
  private final ImpactoService impactoService;
  private final GaleriaService galeriaService;
  private final CatalogoService catalogoService;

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
  public String galeria(@RequestParam(required = false) String periodo,
                        @RequestParam(required = false) String entidad, Model model) {
    model.addAttribute("galeria", galeriaService.armar(periodo, entidad));
    return "publico/galeria";
  }

  @GetMapping("/catalogo")
  public String catalogo(Model model) {
    model.addAttribute("catalogo", catalogoService.armar());
    return "publico/catalogo";
  }

  @GetMapping("/ayuda")
  public String ayuda(@RequestParam(required = false) String rol, Model model) {
    model.addAttribute("rolAyuda", rol);
    return "publico/ayuda";
  }

  @GetMapping("/legal/terminos")
  public String terminos() {
    return "legal/terminos";
  }

  @GetMapping("/legal/privacidad")
  public String privacidad() {
    return "legal/privacidad";
  }
}
