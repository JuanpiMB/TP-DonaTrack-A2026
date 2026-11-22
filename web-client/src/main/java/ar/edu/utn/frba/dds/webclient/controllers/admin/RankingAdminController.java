package ar.edu.utn.frba.dds.webclient.controllers.admin;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.admin.RankingAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;import java.time.YearMonth;


@Controller
@RequestMapping("/admin/ranking")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class RankingAdminController {

  private final RankingAdminService rankingAdminService;

  @GetMapping
  public String ranking(@RequestParam(required = false) Integer anio,
                        @RequestParam(required = false) Integer mes,
                        Model model) {
    try {
      model.addAttribute("ranking", rankingAdminService.ranking(anio, mes));
    } catch (ServicioException e) {
      model.addAttribute("mensaje", "No pudimos cargar el ranking");
      model.addAttribute("detalleMensaje",
          "Algún servicio no está respondiendo. Probá de nuevo en unos minutos.");
      model.addAttribute("tipoMensaje", "error");
    }
    return "administrador/ranking";
  }

  @PostMapping ("/generar")
  public String generar(@RequestParam(required = false) Integer anio,
                        @RequestParam(required = false) Integer mes,
                        Model model) {
    YearMonth hoy = YearMonth.now();
    int anioObjetivo = anio != null ? anio : hoy.getYear();
    int mesObjetivo = mes != null ? mes : hoy.getMonthValue();

    try {
      rankingAdminService.generar(anioObjetivo, mesObjetivo);
      model.addAttribute("mensaje", "Ranking generado");
      model.addAttribute("detalleMensaje",
              "Se calculó el ranking correspondiente a " + mesObjetivo + "/" + anioObjetivo + ".");
      model.addAttribute("tipoMensaje", "exito");
    } catch (ServicioException e) {
      model.addAttribute("mensaje", "No pudimos generar el ranking");
      model.addAttribute("detalleMensaje",
              "El servicio de incentivos no está respondiendo. Probá de nuevo en unos minutos.");
      model.addAttribute("tipoMensaje", "error");
    }
    return ranking(anioObjetivo, mesObjetivo, model);
  }
}
