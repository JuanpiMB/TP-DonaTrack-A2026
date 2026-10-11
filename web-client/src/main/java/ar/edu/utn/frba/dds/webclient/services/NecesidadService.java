package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.BienPedidoDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import ar.edu.utn.frba.dds.webclient.services.api.DonacionesApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NecesidadService {

	private static final List<String> PERIODOS_VALIDOS =
			List.of("DIARIO", "SEMANAL", "MENSUAL", "ANUAL");
	private final DonacionesApiService donacionesApiService;

	public List<NecesidadDTO> obtenerNecesidad(UUID idEntidad){
		return donacionesApiService.obtenerNecesidades(idEntidad);
	}

	public NecesidadDTO crearNecesidad(UUID idEntidad, NecesidadDTO necesidad){
		validar(necesidad);
		return donacionesApiService.crearNecesidad(idEntidad, necesidad);
	}

	public NecesidadDTO modificarNecesidad(UUID idEntidad, UUID idNecesidad, NecesidadDTO necesidad){
		validar(necesidad);
		return donacionesApiService.modificarNecesidad(idEntidad, idNecesidad, necesidad);
	}

	public void eliminarNecesidad (UUID idEntidad, UUID idNecesidad){
		donacionesApiService.eliminarNecesidad(idEntidad, idNecesidad);
	}

	private void validar(NecesidadDTO necesidad) {
		Map<String, String> errores = new LinkedHashMap<>();

		if (esVacio(necesidad.getDescripcion())) {
			errores.put("descripcion", "La descripción es obligatoria");
		}

		if (necesidad.getSubcategoria() == null
				|| necesidad.getSubcategoria().getIdSubcategoria() == null) {
			errores.put("subcategoria", "Elegí una subcategoría");
		}

		if (necesidad.getPeriodo() == null
				|| !PERIODOS_VALIDOS.contains(necesidad.getPeriodo())) {
			errores.put("periodo", "Indicá un período válido");
		}

		validarBienes(necesidad.getBienesPedidos(), errores);

		if (!errores.isEmpty()) {
			throw new ValidacionException(errores);
		}
	}

	private void validarBienes(List<BienPedidoDTO> bienes, Map<String, String> errores) {
		if (bienes == null || bienes.isEmpty()) {
			errores.put("bienesPedidos", "Agregá al menos un bien");
			return;
		}

		for (int i = 0; i < bienes.size(); i++) {
			BienPedidoDTO bien = bienes.get(i);

			if (bien.getBienSolicitado() == null
					|| esVacio(bien.getBienSolicitado().getDescripcion())) {
				errores.put("bienesPedidos[" + i + "].descripcion",
						"Describí el bien solicitado");
			}

			if (bien.getCantidadSolicitada() == null || bien.getCantidadSolicitada() <= 0) {
				errores.put("bienesPedidos[" + i + "].cantidadSolicitada",
						"La cantidad debe ser mayor a cero");
			}
		}
	}

	private boolean esVacio(String texto) {
		return texto == null || texto.isBlank();
	}
}
