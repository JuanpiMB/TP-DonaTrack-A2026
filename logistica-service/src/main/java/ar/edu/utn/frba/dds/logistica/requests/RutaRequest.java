package ar.edu.utn.frba.dds.logistica.requests;

import ar.edu.utn.frba.dds.logistica.domain.camion.PosicionCamion;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = false)
public record RutaRequest(
		UUID idRuta,

		@NotNull(message = "La fecha de la ruta es obligatoria")
		LocalDate fecha,

		@NotNull(message = "El estado de la ruta es obligatorio")
		EstadoRuta estadoRuta,

		PosicionCamion posicionCamion,

		@NotEmpty(message = "La ruta debe tener al menos un destino")
		List<String> destinos,

		@NotNull(message = "El id del camión es obligatorio")
		UUID idCamion
) {
}