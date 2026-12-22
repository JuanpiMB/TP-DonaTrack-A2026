package ar.edu.utn.frba.dds.webclient.controllers.donante;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionDonanteDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import ar.edu.utn.frba.dds.webclient.services.IncentivoService;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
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
@RequestMapping("/donante")
@PreAuthorize("hasRole('DONANTE')")
@RequiredArgsConstructor
public class DashboardController {

	private static final int ULTIMAS = 3;

	private static final List<String> EN_CURSO =
			List.of("ASIGNACION_REALIZADA", "LISTA_PARA_ENTREGAR", "EN_TRASLADO");

	private static final Map<String, String> ESTADOS_CSS = new HashMap<>(Map.of(
			"EN_DEPOSITO", "badge_estado_deposito",
			"ASIGNACION_REALIZADA", "badge_estado_asignada",
			"LISTA_PARA_ENTREGAR", "badge_estado_lista",
			"EN_TRASLADO", "badge_estado_traslado",
			"ENTREGADA", "badge_estado_entregada",
			"ENTREGA_FALLIDA", "badge_estado_fallida",
			"VENCIDA", "badge_estado_vencida"));

	private static final Map<String, String> ESTADOS_TEXTO = new HashMap<>(Map.of(
			"EN_DEPOSITO", "En depósito",
			"ASIGNACION_REALIZADA", "Asignación realizada",
			"LISTA_PARA_ENTREGAR", "Lista para entregar",
			"EN_TRASLADO", "En traslado",
			"ENTREGADA", "Entregada",
			"ENTREGA_FALLIDA", "Entrega fallida",
			"VENCIDA", "Vencida"));

	private final DonacionesApiService donacionesApiService;
	private final IncentivoService incentivoService;

	@GetMapping
	public String dashboard(Model model, HttpSession sesion) {
		UUID donanteId = UUID.fromString((String) sesion.getAttribute("idDominio"));

		model.addAttribute("estadosCss", ESTADOS_CSS);
		model.addAttribute("estadosTexto", ESTADOS_TEXTO);

		cargarDonaciones(model, donanteId);

		if ("HUMANO".equals(sesion.getAttribute("tipoDonante"))) {
			cargarIncentivos(model, donanteId);
		}
		return "donante/dashboard";
	}

	private void cargarDonaciones(Model model, UUID donanteId) {
		try {
			List<DonacionDonanteDTO> donaciones =
					donacionesApiService.obtenerDonacionesDeDonante(donanteId);

			model.addAttribute("ultimasDonaciones", donaciones.stream().limit(ULTIMAS).toList());
			model.addAttribute("enCurso",
					donaciones.stream().filter(d -> EN_CURSO.contains(d.getEstado())).count());
			model.addAttribute("fechaAlta",
					donacionesApiService.obtenerDonante(donanteId).getFechaAlta());

		} catch (ServicioException e) {
			model.addAttribute("ultimasDonaciones", List.of());
			model.addAttribute("enCurso", 0L);
			model.addAttribute("mensaje", "No pudimos cargar tus donaciones");
			model.addAttribute("tipoMensaje", "error");
		}
	}

	private void cargarIncentivos(Model model, UUID donanteId) {
		try {
			model.addAttribute("metricas", incentivoService.metricas(donanteId).orElse(null));
			model.addAttribute("misionActiva", incentivoService.misionActiva(donanteId).orElse(null));
			model.addAttribute("insignias", incentivoService.insignias(donanteId));
		} catch (ServicioException e) {
			model.addAttribute("insignias", List.of());
		}
	}
}