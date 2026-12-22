
package ar.edu.utn.frba.dds.donaciones.requests;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = false)
public record NecesidadRequest(

		@NotBlank(
				message = "La descripción de la necesidad es obligatoria y no puede estar vacía"
		)
		String descripcion,

		@NotNull(
				message = "La necesidad debe pertenecer a una subcategoría"
		)
		Subcategoria subcategoria,

		@NotEmpty(
				message = "La necesidad debe tener al menos un bien solicitado"
		)
		List<BienPedido> bienesPedidos,

		// Puede ser null para necesidades extraordinarias.
		// NecesidadService valida que las recurrentes
		// siempre tengan un período.

		Periodo periodo,

		boolean esExtraordinaria,

		String motivo

) {

	public String getDescripcion() {
		return this.descripcion;
	}

	public Periodo getPeriodo() {
		return this.periodo;
	}

	public boolean isEsExtraordinaria() {
		return this.esExtraordinaria;
	}
}
