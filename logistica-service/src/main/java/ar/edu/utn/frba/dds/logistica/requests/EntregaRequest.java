package ar.edu.utn.frba.dds.logistica.requests;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = false)
public record EntregaRequest(
		UUID idEntrega,

		@NotNull(message = "El estado de la entrega es obligatorio")
		EstadoEntrega estadoEntrega,

		@NotBlank(message = "La dirección de entrega es obligatoria")
		String direccionEntrega,

		@NotNull(message = "La fecha de entrega es obligatoria")
		LocalDateTime fechaEntrega,

		String justificacion,

		List<String> fotos,

		@NotNull(message = "El orden de la entrega es obligatorio")
		Integer orden,

		@NotEmpty(message = "La entrega debe tener al menos una donación resultante asociada")
		List<UUID> idsDonacionesResultantes,

		@NotNull(message = "El id del camión es obligatorio")
		UUID idCamion,

		UUID idRuta,

		@NotNull(message = "El id de la entidad beneficiaria es obligatorio")
		UUID idEntidadBeneficiaria
) {
}