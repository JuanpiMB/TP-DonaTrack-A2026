package ar.edu.utn.frba.dds.webclient.controllers.donante;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.EntidadDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.DonacionesApiService;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/donante/entidades")
@PreAuthorize("hasRole('DONANTE')")
@RequiredArgsConstructor

public class DonanteEntidadController {
	private final DonacionesApiService donacionesApiService;

	private static final Map<String, String> PERIODOS = new HashMap<>(Map.of(
			"DIARIO", "por día",
			"SEMANAL", "por semana",
			"MENSUAL", "por mes",
			"ANUAL", "por año"));

	@GetMapping
	public String entidades(Model model) {
		model.addAttribute("periodos", PERIODOS);

		try {
			List<EntidadDTO> entidades = donacionesApiService.obtenerEntidades();
			Map<UUID, List<NecesidadDTO>> necesidades = new LinkedHashMap<>();
			entidades.forEach(entidad ->
					necesidades.put(entidad.getId(), donacionesApiService.obtenerNecesidades(entidad.getId())));
			model.addAttribute("entidades", entidades);
			model.addAttribute("necesidadesPorEntidad", necesidades);
		} catch (ServicioException e) {
			model.addAttribute("entidades", List.of());
			model.addAttribute("necesidadesPorEntidad", Map.of());
			model.addAttribute("mensaje", "No pudimos cargar las entidades");
			model.addAttribute("tipoMensaje", "error");
		}
		return "donante/entidades";
	 }
	}