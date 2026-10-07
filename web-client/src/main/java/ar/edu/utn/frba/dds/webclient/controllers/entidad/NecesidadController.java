package ar.edu.utn.frba.dds.webclient.controllers.entidad;

import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.NecesidadService;
import jakarta.servlet.http.HttpSession;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/entidad/necesidades")
@RequiredArgsConstructor
public class NecesidadController {

	private final NecesidadService necesidadService;

	@GetMapping
	public String necesidades(Model model, HttpSession sesion) {
		UUID idEntidad = UUID.fromString((String) sesion.getAttribute("idDominio"));
		try {
			model.addAttribute("necesidades", necesidadService.obtenerNecesidad(idEntidad));
		} catch (ServicioException e) {
			model.addAttribute("mensaje", "No pudimos cargar tus necesidades");
			model.addAttribute("tipoMensaje", "error");
		}
		return "entidad/necesidades";
	}
}
