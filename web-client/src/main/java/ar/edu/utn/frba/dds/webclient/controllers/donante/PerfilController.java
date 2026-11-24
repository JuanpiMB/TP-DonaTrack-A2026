package ar.edu.utn.frba.dds.webclient.controllers.donante;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonantePerfilDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.donante.DonantePerfilForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.IncentivoService;
import ar.edu.utn.frba.dds.webclient.services.PerfilService;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/donante/perfil")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class PerfilController {

	private final DonacionesApiService donacionesApiService;
	private final IncentivoService incentivoService;
	private final PerfilService perfilService;

	@GetMapping
	public String perfil(Model model, HttpSession sesion){
		UUID donanteId = UUID.fromString((String) sesion.getAttribute("idDominio"));

		try{
			DonantePerfilDTO donante = donacionesApiService.obtenerDonante(donanteId);
			model.addAttribute("donante", donante);
			if (!model.containsAttribute("perfil")) {
				model.addAttribute("perfil", perfilService.formularioDe(donante));
			}
		} catch (ServicioException e) {
			model.addAttribute("mensaje", "No pudimos cargar tus datos");
			model.addAttribute("tipoMensaje", "error");
		}
		if (!model.containsAttribute("erroresPerfil")) {
			model.addAttribute("erroresPerfil", Map.of());
		}

		if ("HUMANO".equals(sesion.getAttribute("tipoDonante"))) {
			try {
				model.addAttribute("metricas", incentivoService.metricas(donanteId).orElse(null));
			} catch (ServicioException e) {
				model.addAttribute("metricas", null);
			}
		}
		return "donante/perfil";
	}

	@PostMapping
	public String guardar(@ModelAttribute("perfil") DonantePerfilForm form, HttpSession sesion,
	                      RedirectAttributes redirect) {
		UUID donanteId = UUID.fromString((String) sesion.getAttribute("idDominio"));
		boolean humano = "HUMANO".equals(sesion.getAttribute("tipoDonante"));
		try {
			String nombre = perfilService.actualizarDonante(donanteId, humano, form);
			sesion.setAttribute("nombre", nombre);
			redirect.addFlashAttribute("mensaje", "Guardamos tus datos");
			redirect.addFlashAttribute("tipoMensaje", "exito");
		} catch (ValidacionException e) {
			redirect.addFlashAttribute("perfil", form);
			redirect.addFlashAttribute("erroresPerfil", e.getErrores());
			redirect.addFlashAttribute("mensaje", "Revisá los datos marcados");
			redirect.addFlashAttribute("tipoMensaje", "error");
		} catch (ServicioException e) {
			redirect.addFlashAttribute("perfil", form);
			redirect.addFlashAttribute("mensaje", "No pudimos guardar tus datos");
			redirect.addFlashAttribute("detalleMensaje",
					"El servicio no está respondiendo. Probá de nuevo en unos minutos.");
			redirect.addFlashAttribute("tipoMensaje", "error");
		}
		return "redirect:/donante/perfil";
	}
}
