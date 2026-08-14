package ar.edu.utn.frba.dds.logistica.requests;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = false)
public record CambioEstadoEntregaRequest(
		@NotNull(message = "El estado de la entrega es obligatorio")
		EstadoEntrega estadoEntrega,

		List<String> fotos,

		String justificacion
) {
}
