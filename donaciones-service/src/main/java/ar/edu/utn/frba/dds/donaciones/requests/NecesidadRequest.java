package ar.edu.utn.frba.dds.donaciones.requests;


import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = false)
public record NecesidadRequest(
		@NotBlank(message = "La descripción de la necesidad es obligatoria y no puede estar vacía") String descripcion,
		@NotNull (message="La necesidad debe pertenecer a una subcategoria") Subcategoria subcategoria,
		@NotNull (message="La necesidad debe tener al menos un bien solicitado") List<BienPedido> bienesPedidos,
		@NotNull (message="Se debe indicar el periodo de la necesidad") Periodo periodo,
		@NotNull(message = "Debe especificar si es extraordinaria o no") boolean esExtraordinaria
) {

	public String getDescripcion(){
		return this.descripcion;
	}

	public Periodo getPeriodo(){
		return this.periodo;
	}

	public boolean isEsExtraordinaria(){
		return this.esExtraordinaria;
	}
}
