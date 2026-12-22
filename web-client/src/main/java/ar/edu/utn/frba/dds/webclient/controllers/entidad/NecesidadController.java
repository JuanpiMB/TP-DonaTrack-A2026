
package ar.edu.utn.frba.dds.webclient.controllers.entidad;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienPedidoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.NecesidadNuevaForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import ar.edu.utn.frba.dds.webclient.services.NecesidadService;

import jakarta.servlet.http.HttpSession;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entidad/necesidades")
@PreAuthorize("hasRole('ENTIDAD')")
@RequiredArgsConstructor
public class NecesidadController {

	private final NecesidadService necesidadService;
	private final DonacionesApiService donacionesApiService;

	// LISTAR NECESIDADES

	@GetMapping
	public String listarNecesidades(
			Model model,
			HttpSession sesion) {

		UUID idEntidad = obtenerIdEntidad(sesion);

		if (idEntidad == null) {
			return "redirect:/login";
		}

		try {

			List<NecesidadDTO> necesidades = necesidadService.obtenerNecesidad(idEntidad);

			model.addAttribute("necesidades", necesidades);
			cargarResumen(model, necesidades);

		} catch (ServicioException e) {

			model.addAttribute(
					"necesidades",
					Collections.emptyList()
			);

			model.addAttribute(
					"mensaje",
					"No pudimos cargar tus necesidades"
			);

			model.addAttribute("tipoMensaje", "error");
		}

		return "entidad/necesidades";
	}

	@GetMapping("/nueva")
	public String mostrarFormularioNuevaNecesidad(
			@RequestParam(required = false) String tipo,
			Model model,
			HttpSession sesion) {

		if (obtenerIdEntidad(sesion) == null) {
			return "redirect:/login";
		}

		if (!model.containsAttribute("form")) {
			NecesidadNuevaForm form = new NecesidadNuevaForm();
			if ("extraordinaria".equalsIgnoreCase(tipo)) {
				form.setTipoNecesidad("EXTRAORDINARIA");
			}
			model.addAttribute("form", form);
		}
		if (!model.containsAttribute("errores")) {
			model.addAttribute("errores", Map.of());
		}

		cargarCategorias(model);

		return "entidad/necesidad-nueva";
	}

	@PostMapping
	public String publicarNecesidad(
			@ModelAttribute("form") NecesidadNuevaForm form,
			HttpSession sesion,
			RedirectAttributes redirect) {

		UUID idEntidad = obtenerIdEntidad(sesion);

		if (idEntidad == null) {
			return "redirect:/login";
		}

		try {
			necesidadService.publicar(idEntidad, form);
			redirect.addFlashAttribute("mensaje", "Necesidad publicada correctamente");
			redirect.addFlashAttribute("tipoMensaje", "exito");
			return "redirect:/entidad/necesidades";
		} catch (ValidacionException e) {
			redirect.addFlashAttribute("form", form);
			redirect.addFlashAttribute("errores", e.getErrores());
			avisarError(redirect, "Revisá los datos marcados", e.getErrores().get("general"));
		} catch (ServicioException e) {
			redirect.addFlashAttribute("form", form);
			avisarError(redirect, "No pudimos publicar la necesidad",
					"El servicio de donaciones no está respondiendo. Probá de nuevo en unos minutos.");
		}

		return "redirect:/entidad/necesidades/nueva";
	}

	private void avisarError(RedirectAttributes redirect, String mensaje, String detalle) {
		redirect.addFlashAttribute("mensaje", mensaje);
		redirect.addFlashAttribute("detalleMensaje", detalle);
		redirect.addFlashAttribute("tipoMensaje", "error");
	}

	// CARGAR CATEGORÍAS

	private void cargarCategorias(Model model) {

		try {

			model.addAttribute(
					"categorias",
					donacionesApiService.obtenerCategorias()
			);

		} catch (ServicioException e) {

			model.addAttribute(
					"categorias",
					Collections.emptyList()
			);
		}
	}

	// Demo: adelanta el período de una necesidad recurrente para ver cómo se renueva sola
	@PostMapping("/{idNecesidad}/fin-de-periodo")
	public String simularFinDePeriodo(@PathVariable UUID idNecesidad, HttpSession sesion,
	                                  RedirectAttributes redirect) {
		UUID idEntidad = obtenerIdEntidad(sesion);
		try {
			donacionesApiService.simularFinDePeriodo(idEntidad, idNecesidad);
			redirect.addFlashAttribute("mensaje", "Período renovado");
			redirect.addFlashAttribute("detalleMensaje",
					"Simulamos que terminó el período: la necesidad vuelve a pedir la cantidad completa.");
			redirect.addFlashAttribute("tipoMensaje", "exito");
		} catch (ServicioException e) {
			redirect.addFlashAttribute("mensaje", "No pudimos simular el fin de período");
			redirect.addFlashAttribute("detalleMensaje",
					"Revisá que donaciones-service tenga demo.simular-periodos=true.");
			redirect.addFlashAttribute("tipoMensaje", "error");
		}
		return "redirect:/entidad/necesidades";
	}

	// OBTENER ID DE LA ENTIDAD AUTENTICADA

	private UUID obtenerIdEntidad(HttpSession sesion) {

		Object idDominio = sesion.getAttribute("idDominio");

		if (idDominio == null) {
			return null;
		}

		try {

			return UUID.fromString(
					idDominio.toString()
			);

		} catch (IllegalArgumentException e) {

			return null;
		}
	}

	private void cargarResumen(Model model, List<NecesidadDTO> necesidades) {

		long extraordinarias = necesidades.stream()
				.filter(NecesidadDTO::isEsExtraordinaria)
				.count();

		long activas = necesidades.stream()
				.filter(necesidad -> !necesidad.isEsExtraordinaria() || !necesidad.isSatisfecha())
				.count();

		double sumaPorcentajes = 0;
		int bienesConPedido = 0;

		for (NecesidadDTO necesidad : necesidades) {
			if (necesidad.getBienesPedidos() == null) {
				continue;
			}
			for (BienPedidoDTO bien : necesidad.getBienesPedidos()) {
				if (bien.getCantidadSolicitada() == null || bien.getCantidadSolicitada() <= 0) {
					continue;
				}
				int cubiertoBien = bien.getCantidadCubierta() != null ? bien.getCantidadCubierta() : 0;
				sumaPorcentajes += Math.min(100.0, cubiertoBien * 100.0 / bien.getCantidadSolicitada());
				bienesConPedido++;
			}
		}

		model.addAttribute("totalActivas", activas);
		model.addAttribute("totalExtraordinarias", extraordinarias);
		model.addAttribute("totalRecurrentes", necesidades.size() - extraordinarias);
		model.addAttribute(
				"porcentajeCubierto",
				bienesConPedido > 0 ? Math.round(sumaPorcentajes / bienesConPedido) : 0
		);
	}
}
