package ar.edu.utn.frba.dds.donaciones.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = false)
public record CambioEstadoDonacionRequest(
		@NotBlank(message = "El estado destino es obligatorio") String estado,
		String motivo
) {
}
