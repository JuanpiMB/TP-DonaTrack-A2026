package ar.edu.utn.frba.dds.donaciones.requests;


import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = false)
public record NecesidadRequest(
		Long id,
		@NotBlank(message =  "La descripción de la necesidad es obligatoria y no puede estar vacía") String descripcion,
		@NotNull(message = "La cantidad solicitada es obligatoria")
		@Min(value = 1, message = "La cantidad solicitada debe ser al menos 1")
		Integer cantidadSolicitada,
		Periodo periodo,
		@NotNull(message = "Debe especificar si es extraordinaria o no") Boolean esExtraordinaria
) {
	public Long getNecesidadId(){
		return this.id;
	}

	public String getDescripcion(){
		return this.descripcion;
	}

	public Integer getCantidadSolicitada(){
		return this.cantidadSolicitada;
	}

	public Periodo getPeriodo(){
		return this.periodo;
	}

	public Boolean isEsExtraordinaria(){
		return this.esExtraordinaria;
	}
}
