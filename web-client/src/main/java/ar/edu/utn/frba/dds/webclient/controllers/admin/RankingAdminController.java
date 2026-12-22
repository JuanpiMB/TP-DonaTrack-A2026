package ar.edu.utn.frba.dds.webclient.controllers.admin;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.admin.RankingAdminService;
import java.time.YearMonth;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/ranking")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class RankingAdminController {

  private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");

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

  @PostMapping("/generar")
  public String generar(@RequestParam(required = false) Integer anio,
                        @RequestParam(required = false) Integer mes,
                        RedirectAttributes redirect) {
    YearMonth hoy = YearMonth.now(ZONA);
    int anioObjetivo = anio != null ? anio : hoy.getYear();
    int mesObjetivo = mes != null ? mes : hoy.getMonthValue();

    try {
      rankingAdminService.generar(anioObjetivo, mesObjetivo);
      redirect.addFlashAttribute("mensaje", "Ranking generado");
      redirect.addFlashAttribute("detalleMensaje",
          "Se calculó el ranking de " + mesObjetivo + "/" + anioObjetivo
              + " con las misiones cumplidas hasta ahora.");
      redirect.addFlashAttribute("tipoMensaje", "exito");
    } catch (ServicioException e) {
      redirect.addFlashAttribute("mensaje", "No pudimos generar el ranking");
      redirect.addFlashAttribute("detalleMensaje",
          "El servicio de incentivos no está respondiendo. Probá de nuevo en unos minutos.");
      redirect.addFlashAttribute("tipoMensaje", "error");
    }
    redirect.addAttribute("anio", anioObjetivo);
    redirect.addAttribute("mes", mesObjetivo);
    return "redirect:/admin/ranking";
  }
}
