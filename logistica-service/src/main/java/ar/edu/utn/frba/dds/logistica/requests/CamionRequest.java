package ar.edu.utn.frba.dds.logistica.requests;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = false)
public record CamionRequest(
		UUID idCamion,

		@NotBlank(message = "La pantente es obligatoria")
		String patente,

		@NotNull(message = "La capacidad de volumen es obligatoria")
		Double capacidadVolumenM3,

		@NotNull(message = "La altura es obligatoria")
		Double alturaM,

		@NotNull(message = "La capacidad de carga es obligatoria")
		Double capacidadCargaKG,

		Boolean activo
) {
}
