
package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienPedidoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.SubcategoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.entidad.NecesidadNuevaForm;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
public class NecesidadService {

	private static final List<String> PERIODOS_VALIDOS =
			List.of("DIARIO", "SEMANAL", "MENSUAL", "ANUAL");

	private static final List<String> UNIDADES =
			List.of("unidades", "paquetes", "kilogramos", "litros");

	private final DonacionesApiService donacionesApiService;
	private final ObjectMapper objectMapper;

	// OBTENER NECESIDADES

	public List<NecesidadDTO> obtenerNecesidad(UUID idEntidad) {

		return donacionesApiService.obtenerNecesidades(idEntidad);
	}

	public void publicar(UUID idEntidad, NecesidadNuevaForm form) {
		Map<String, String> errores = new LinkedHashMap<>();

		SubcategoriaDTO subcategoria = buscarSubcategoria(form.getSubcategoriaId());
		if (subcategoria == null) {
			errores.put("subcategoriaId", "Elegí una subcategoría de la lista.");
		}
		if (esVacio(form.getBienDescripcion())) {
			errores.put("bienDescripcion", "Describí el bien que necesitan.");
		}
		Integer cantidad = entero(form.getCantidad());
		if (cantidad == null || cantidad <= 0) {
			errores.put("cantidad", "Ingresá una cantidad entera mayor a cero.");
		}
		if (!UNIDADES.contains(String.valueOf(form.getUnidad()))) {
			errores.put("unidad", "Elegí una unidad.");
		}
		if (esVacio(form.getDescripcion())) {
			errores.put("descripcion", "Contá para qué necesita estos bienes tu organización.");
		}
		Boolean esPerecedero = "true".equals(form.getEsPerecedero()) ? Boolean.TRUE
				: "false".equals(form.getEsPerecedero()) ? Boolean.FALSE : null;
		if (esPerecedero == null) {
			errores.put("esPerecedero", "Indicá si el bien es perecedero.");
		}
		Double pesoKg = medida(form.getPesoKg(), "pesoKg", "el peso", errores);
		Double volumenM3 = medida(form.getVolumenM3(), "volumenM3", "el volumen", errores);

		boolean esExtraordinaria = "EXTRAORDINARIA".equals(form.getTipoNecesidad());
		if (!esExtraordinaria && !"RECURRENTE".equals(form.getTipoNecesidad())) {
			errores.put("tipoNecesidad", "Elegí si la necesidad es recurrente o extraordinaria.");
		} else if (!esExtraordinaria && !PERIODOS_VALIDOS.contains(String.valueOf(form.getPeriodo()))) {
			errores.put("periodo", "Elegí cada cuánto se renueva la necesidad.");
		} else if (esExtraordinaria && esVacio(form.getMotivo())) {
			errores.put("motivo", "Contá qué pasó para que necesiten estos bienes.");
		}

		if (!errores.isEmpty()) {
			throw new ValidacionException(errores);
		}

		BienDTO bien = new BienDTO();
		bien.setDescripcion(form.getBienDescripcion().trim());
		bien.setUnidad(form.getUnidad());
		bien.setSubcategoria(subcategoria);
		bien.setEsPerecedero(esPerecedero);
		bien.setPesoKg(pesoKg);
		bien.setVolumenM3(volumenM3);

		BienPedidoDTO bienPedido = new BienPedidoDTO();
		bienPedido.setBienSolicitado(bien);
		bienPedido.setCantidadSolicitada(cantidad);
		bienPedido.setCantidadCubierta(0);

		NecesidadDTO necesidad = new NecesidadDTO();
		necesidad.setDescripcion(form.getDescripcion().trim());
		necesidad.setSubcategoria(subcategoria);
		necesidad.setBienesPedidos(List.of(bienPedido));
		necesidad.setPeriodo(esExtraordinaria ? null : form.getPeriodo());
		necesidad.setEsExtraordinaria(esExtraordinaria);
		necesidad.setMotivo(esExtraordinaria ? form.getMotivo().trim() : null);

		try {
			donacionesApiService.crearNecesidad(idEntidad, necesidad);
		} catch (ServicioException e) {
			Map<String, String> deLaApi = erroresDeLaApi(e);
			if (deLaApi.isEmpty()) {
				throw e;
			}
			throw new ValidacionException(deLaApi);
		}
	}

	private SubcategoriaDTO buscarSubcategoria(String idSubcategoria) {
		if (esVacio(idSubcategoria)) {
			return null;
		}
		for (CategoriaDTO categoria : donacionesApiService.obtenerCategorias()) {
			for (SubcategoriaDTO subcategoria
					: Objects.requireNonNullElse(categoria.getSubcategorias(), List.<SubcategoriaDTO>of())) {
				if (subcategoria.getIdSubcategoria() != null
						&& subcategoria.getIdSubcategoria().toString().equals(idSubcategoria)) {
					SubcategoriaDTO referencia = new SubcategoriaDTO();
					referencia.setIdSubcategoria(subcategoria.getIdSubcategoria());
					referencia.setNombre(subcategoria.getNombre());
					return referencia;
				}
			}
		}
		return null;
	}

	private Map<String, String> erroresDeLaApi(ServicioException e) {
		Map<String, String> errores = new LinkedHashMap<>();
		if (!(e.getCause() instanceof WebClientResponseException respuesta)
				|| respuesta.getStatusCode().value() != 400) {
			return errores;
		}
		try {
			JsonNode cuerpo = objectMapper.readTree(respuesta.getResponseBodyAsString());
			cuerpo.path("errores").fields().forEachRemaining(error -> errores.merge(
					campoDelFormulario(error.getKey()), error.getValue().asText(), (a, b) -> a + " " + b));
			if (errores.isEmpty() && cuerpo.hasNonNull("message")) {
				errores.put("general", cuerpo.get("message").asText());
			}
		} catch (JsonProcessingException ex) {
			errores.clear();
		}
		return errores;
	}

	private static String campoDelFormulario(String clave) {
		if (clave.equals("descripcion") || clave.equals("periodo") || clave.equals("motivo")) {
			return clave;
		}
		if (clave.contains("subcategoria")) {
			return "subcategoriaId";
		}
		if (clave.endsWith("cantidadSolicitada")) {
			return "cantidad";
		}
		if (clave.endsWith(".descripcion")) {
			return "bienDescripcion";
		}
		for (String campo : List.of("unidad", "esPerecedero", "pesoKg", "volumenM3")) {
			if (clave.endsWith("." + campo)) {
				return campo;
			}
		}
		return "general";
	}

	private Double medida(String valor, String campo, String nombre, Map<String, String> errores) {
		if (esVacio(valor)) {
			return null;
		}
		Double numero = decimal(valor);
		if (numero == null || !Double.isFinite(numero) || numero < 0) {
			errores.put(campo, "Ingresá " + nombre + " como número mayor o igual a cero, o dejalo vacío.");
			return null;
		}
		return numero;
	}

	private static Double decimal(String valor) {
		try {
			return Double.valueOf(valor.trim().replace(',', '.'));
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static Integer entero(String valor) {
		try {
			return valor == null || valor.isBlank() ? null : Integer.valueOf(valor.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	// MODIFICAR NECESIDAD

	public NecesidadDTO modificarNecesidad(
			UUID idEntidad,
			UUID idNecesidad,
			NecesidadDTO necesidad) {

		validar(necesidad);

		return donacionesApiService.modificarNecesidad(
				idEntidad,
				idNecesidad,
				necesidad
		);
	}

	// ELIMINAR NECESIDAD

	public void eliminarNecesidad(
			UUID idEntidad,
			UUID idNecesidad) {

		donacionesApiService.eliminarNecesidad(
				idEntidad,
				idNecesidad
		);
	}

	// VALIDAR NECESIDAD

	private void validar(NecesidadDTO necesidad) {

		Map<String, String> errores = new LinkedHashMap<>();

		if (necesidad == null) {

			errores.put(
					"necesidad",
					"Los datos de la necesidad son obligatorios"
			);

			throw new ValidacionException(errores);
		}

		// VALIDAR DESCRIPCIÓN

		if (esVacio(necesidad.getDescripcion())) {

			errores.put(
					"descripcion",
					"La descripción es obligatoria"
			);
		}

		// VALIDAR SUBCATEGORÍA

		if (necesidad.getSubcategoria() == null
				|| necesidad.getSubcategoria()
				.getIdSubcategoria() == null) {

			errores.put(
					"subcategoria",
					"Elegí una subcategoría"
			);
		}

		// VALIDAR PERÍODO SEGÚN TIPO DE NECESIDAD

		if (!necesidad.isEsExtraordinaria()) {

			// Las recurrentes deben tener un período válido.

			if (necesidad.getPeriodo() == null
					|| !PERIODOS_VALIDOS.contains(
					necesidad.getPeriodo())) {

				errores.put(
						"periodo",
						"Las necesidades recurrentes "
								+ "deben tener un período válido"
				);
			}

		} else {

			// Las extraordinarias pueden no tener período.
			// Si se informa alguno, debe ser válido.

			if (necesidad.getPeriodo() != null
					&& !PERIODOS_VALIDOS.contains(
					necesidad.getPeriodo())) {

				errores.put(
						"periodo",
						"El período indicado no es válido"
				);
			}
		}

		// VALIDAR BIENES SOLICITADOS

		validarBienes(
				necesidad.getBienesPedidos(),
				errores
		);

		if (!errores.isEmpty()) {
			throw new ValidacionException(errores);
		}
	}

	// VALIDAR LISTA DE BIENES

	private void validarBienes(
			List<BienPedidoDTO> bienes,
			Map<String, String> errores) {

		if (bienes == null || bienes.isEmpty()) {

			errores.put(
					"bienesPedidos",
					"Agregá al menos un bien"
			);

			return;
		}

		for (int i = 0; i < bienes.size(); i++) {

			BienPedidoDTO bien = bienes.get(i);

			if (bien == null) {

				errores.put(
						"bienesPedidos[" + i + "]",
						"El bien solicitado no es válido"
				);

				continue;
			}

			if (bien.getBienSolicitado() == null
					|| esVacio(
					bien.getBienSolicitado()
							.getDescripcion())) {

				errores.put(
						"bienesPedidos[" + i + "].descripcion",
						"Describí el bien solicitado"
				);
			}

			if (bien.getCantidadSolicitada() == null
					|| bien.getCantidadSolicitada() <= 0) {

				errores.put(
						"bienesPedidos[" + i + "].cantidadSolicitada",
						"La cantidad debe ser mayor a cero"
				);
			}
		}
	}

	private boolean esVacio(String texto) {
		return texto == null || texto.isBlank();
	}
}
