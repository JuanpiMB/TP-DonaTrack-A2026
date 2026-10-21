
package ar.edu.utn.frba.dds.webclient.controllers.entidad;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienPedidoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.SubcategoriaDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import ar.edu.utn.frba.dds.webclient.services.NecesidadService;

import jakarta.servlet.http.HttpSession;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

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

	// MOSTRAR FORMULARIO

	@GetMapping("/nueva")
	public String mostrarFormularioNuevaNecesidad(
			@RequestParam(required = false) String tipo,
			Model model,
			HttpSession sesion) {

		UUID idEntidad = obtenerIdEntidad(sesion);

		if (idEntidad == null) {
			return "redirect:/login";
		}

		model.addAttribute(
				"necesidad",
				new NecesidadDTO()
		);

		model.addAttribute(
				"tipoInicial",
				"extraordinaria".equalsIgnoreCase(tipo) ? "EXTRAORDINARIA" : "RECURRENTE"
		);

		cargarCategorias(model);

		return "entidad/necesidad-nueva";
	}

	// PUBLICAR NECESIDAD

	@PostMapping
	public String publicarNecesidad(
			@RequestParam UUID subcategoriaId,
			@RequestParam String bienDescripcion,
			@RequestParam Integer cantidad,
			@RequestParam String unidad,
			@RequestParam String descripcion,
			@RequestParam String tipoNecesidad,
			@RequestParam(required = false) String periodo,

			@RequestParam Boolean esPerecedero,
			@RequestParam(required = false) Double pesoKg,
			@RequestParam(required = false) Double volumenM3,

			HttpSession sesion,
			Model model,
			RedirectAttributes redirect) {

		UUID idEntidad = obtenerIdEntidad(sesion);

		if (idEntidad == null) {
			return "redirect:/login";
		}

		try {

			// VALIDAR DATOS OBLIGATORIOS

			if (descripcion == null || descripcion.isBlank()) {
				throw new IllegalArgumentException(
						"La descripción de la necesidad es obligatoria."
				);
			}

			if (bienDescripcion == null || bienDescripcion.isBlank()) {
				throw new IllegalArgumentException(
						"La descripción del bien es obligatoria."
				);
			}

			if (cantidad == null || cantidad <= 0) {
				throw new IllegalArgumentException(
						"La cantidad debe ser mayor a cero."
				);
			}

			if (unidad == null || unidad.isBlank()) {
				throw new IllegalArgumentException(
						"Tenés que seleccionar una unidad."
				);
			}

			// VALIDAR PERECIBILIDAD

			if (esPerecedero == null) {
				throw new IllegalArgumentException(
						"Indicá si el bien es perecedero."
				);
			}

			// VALIDAR PESO OPCIONAL

			if (pesoKg != null
					&& (!Double.isFinite(pesoKg) || pesoKg < 0)) {

				throw new IllegalArgumentException(
						"El peso debe ser un número válido "
								+ "mayor o igual a cero."
				);
			}

			// VALIDAR VOLUMEN OPCIONAL

			if (volumenM3 != null
					&& (!Double.isFinite(volumenM3)
					|| volumenM3 < 0)) {

				throw new IllegalArgumentException(
						"El volumen debe ser un número válido "
								+ "mayor o igual a cero."
				);
			}

			// VALIDAR TIPO DE NECESIDAD

			boolean esExtraordinaria;

			if ("EXTRAORDINARIA".equals(tipoNecesidad)) {

				esExtraordinaria = true;

			} else if ("RECURRENTE".equals(tipoNecesidad)) {

				esExtraordinaria = false;

			} else {

				throw new IllegalArgumentException(
						"El tipo de necesidad no es válido."
				);
			}

			// VALIDAR PERÍODO SEGÚN TIPO DE NECESIDAD

			List<String> periodosValidos =
					List.of("DIARIO", "SEMANAL", "MENSUAL", "ANUAL");

			if (!esExtraordinaria
					&& (periodo == null
					|| !periodosValidos.contains(periodo))) {

				throw new IllegalArgumentException(
						"Las necesidades recurrentes "
								+ "deben tener un período válido."
				);
			}

			// CAMBIO PRINCIPAL:
			// Las extraordinarias no tienen periodicidad.

			String periodoFinal = esExtraordinaria
					? null
					: periodo;

			// OBTENER CATEGORÍAS REALES

			List<CategoriaDTO> categorias =
					donacionesApiService.obtenerCategorias();

			SubcategoriaDTO subcategoria =
					buscarSubcategoria(categorias, subcategoriaId);

			if (subcategoria == null) {

				throw new IllegalArgumentException(
						"La subcategoría seleccionada no existe."
				);
			}

			// CONSTRUIR BIEN SOLICITADO

			BienDTO bien = new BienDTO();

			bien.setDescripcion(bienDescripcion.trim());
			bien.setUnidad(unidad);
			bien.setSubcategoria(subcategoria);

			// UTILIZAR LOS VALORES INGRESADOS

			bien.setEsPerecedero(esPerecedero);
			bien.setPesoKg(pesoKg);
			bien.setVolumenM3(volumenM3);

			// CONSTRUIR BIEN PEDIDO

			BienPedidoDTO bienPedido = new BienPedidoDTO();

			bienPedido.setBienSolicitado(bien);
			bienPedido.setCantidadSolicitada(cantidad);
			bienPedido.setCantidadCubierta(0);

			// CONSTRUIR NECESIDAD

			NecesidadDTO necesidad = new NecesidadDTO();

			necesidad.setDescripcion(descripcion.trim());
			necesidad.setSubcategoria(subcategoria);
			necesidad.setBienesPedidos(List.of(bienPedido));
			necesidad.setPeriodo(periodoFinal);
			necesidad.setEsExtraordinaria(esExtraordinaria);

			// GUARDAR EN DONACIONES

			necesidadService.crearNecesidad(
					idEntidad,
					necesidad
			);

			// CONFIRMAR PUBLICACIÓN

			redirect.addFlashAttribute(
					"mensaje",
					"Necesidad publicada correctamente"
			);

			redirect.addFlashAttribute(
					"tipoMensaje",
					"exito"
			);

			return "redirect:/entidad/necesidades";

		} catch (IllegalArgumentException e) {

			model.addAttribute(
					"mensajeError",
					e.getMessage()
			);

		} catch (ValidacionException e) {

			model.addAttribute(
					"mensajeError",
					String.join(". ", e.getErrores().values())
			);

		} catch (ServicioException e) {

			model.addAttribute(
					"mensajeError",
					"No pudimos guardar la necesidad. "
							+ "Verificá los datos o intentá nuevamente."
			);
		}

		cargarCategorias(model);

		return "entidad/necesidad-nueva";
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

			if (!model.containsAttribute("mensajeError")) {

				model.addAttribute(
						"mensajeError",
						"No pudimos cargar las categorías."
				);
			}
		}
	}

	// BUSCAR SUBCATEGORÍA POR UUID

	private SubcategoriaDTO buscarSubcategoria(
			List<CategoriaDTO> categorias,
			UUID subcategoriaId) {

		if (categorias == null || subcategoriaId == null) {
			return null;
		}

		for (CategoriaDTO categoria : categorias) {

			if (categoria.getSubcategorias() == null) {
				continue;
			}

			for (SubcategoriaDTO subcategoria
					: categoria.getSubcategorias()) {

				if (subcategoriaId.equals(
						subcategoria.getIdSubcategoria())) {

					SubcategoriaDTO referencia =
							new SubcategoriaDTO();

					referencia.setIdSubcategoria(
							subcategoria.getIdSubcategoria()
					);

					referencia.setNombre(
							subcategoria.getNombre()
					);

					return referencia;
				}
			}
		}

		return null;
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

		long solicitado = 0;
		long cubierto = 0;

		for (NecesidadDTO necesidad : necesidades) {
			if (necesidad.getBienesPedidos() == null) {
				continue;
			}
			for (BienPedidoDTO bien : necesidad.getBienesPedidos()) {
				int pedido = bien.getCantidadSolicitada() != null ? bien.getCantidadSolicitada() : 0;
				int cubiertoBien = bien.getCantidadCubierta() != null ? bien.getCantidadCubierta() : 0;
				solicitado += pedido;
				cubierto += Math.min(pedido, cubiertoBien);
			}
		}

		model.addAttribute("totalExtraordinarias", extraordinarias);
		model.addAttribute("totalRecurrentes", necesidades.size() - extraordinarias);
		model.addAttribute(
				"porcentajeCubierto",
				solicitado > 0 ? Math.round(cubierto * 100.0 / solicitado) : 0
		);
	}
}
