package ar.edu.utn.frba.dds.logistica.requests;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = false)
public record CambioEstadoRutaRequest(
		@NotNull(message = "El estado de la ruta es obligatorio")
		EstadoRuta estadoRuta
) {
}
