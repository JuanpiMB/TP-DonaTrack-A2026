package ar.edu.utn.frba.dds.webclient.controllers.donante;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.IncentivoService;
import jakarta.servlet.http.HttpSession;
import java.util.UUID;
import org.springframework.ui.Model;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/donante/incentivos")
@PreAuthorize("hasAuthority('DONANTE_HUMANO')")
@RequiredArgsConstructor
public class DonanteIncentivoController {
	private final IncentivoService incentivoService;

	@GetMapping
	public String incentivos(Model model, HttpSession session) {
		UUID donanteId = UUID.fromString((String) session.getAttribute("idDominio"));
		try {
			model.addAttribute("insignias", incentivoService.insignias(donanteId));
			model.addAttribute("misionesCompletadas", incentivoService.misionesCompletadas(donanteId));
			model.addAttribute("metricas", incentivoService.metricas(donanteId));
			model.addAttribute("misionActiva", incentivoService.misionActiva(donanteId).orElse(null));
		} catch (ServicioException e) {
			model.addAttribute("mensaje", "No pudimos cargar tus incentivos");
			model.addAttribute("tipoMensaje", "error");
		}
		return "donante/incentivos";
	}
}
