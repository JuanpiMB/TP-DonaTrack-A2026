package ar.edu.utn.frba.dds.webclient.controllers.donante;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.IncentivoService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/donante/incentivos")
@PreAuthorize("hasAuthority('DONANTE_HUMANO')")
@RequiredArgsConstructor
public class DonanteIncentivoController {

	private final IncentivoService incentivoService;

	@GetMapping
	public String incentivos(Model model, HttpSession session) {
		UUID donanteId = idDonante(session);
		try {
			model.addAttribute("insignias", incentivoService.insignias(donanteId));
			model.addAttribute("misionesCompletadas", incentivoService.misionesCompletadas(donanteId));
			model.addAttribute("metricas", incentivoService.metricas(donanteId).orElse(null));
			model.addAttribute("misionActiva", incentivoService.misionActiva(donanteId).orElse(null));
			model.addAttribute("ranking", incentivoService.ultimoRanking().orElse(null));
		} catch (ServicioException e) {
			model.addAttribute("insignias", List.of());
			model.addAttribute("misionesCompletadas", List.of());
			model.addAttribute("mensaje", "No pudimos cargar tus incentivos");
			model.addAttribute("tipoMensaje", "error");
		}
		return "donante/incentivos";
	}

	@PostMapping("/insignias/{insigniaId}/visibilidad")
	public String cambiarVisibilidad(@PathVariable String insigniaId,
	                                 @RequestParam(defaultValue = "false") boolean esVisible,
	                                 HttpSession session, RedirectAttributes redirect) {
		try {
			incentivoService.cambiarVisibilidad(idDonante(session), insigniaId, esVisible);
			redirect.addFlashAttribute("mensaje", "Preferencia guardada");
			redirect.addFlashAttribute("tipoMensaje", "exito");
		} catch (ServicioException e) {
			redirect.addFlashAttribute("mensaje", "No pudimos guardar la preferencia");
			redirect.addFlashAttribute("tipoMensaje", "error");
		}
		return "redirect:/donante/incentivos";
	}

	private static UUID idDonante(HttpSession session) {
		return UUID.fromString((String) session.getAttribute("idDominio"));
	}
}