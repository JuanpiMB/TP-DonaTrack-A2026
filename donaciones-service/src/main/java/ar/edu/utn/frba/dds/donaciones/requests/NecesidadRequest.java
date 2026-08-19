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

@JsonIgnoreProperties(ignoreUnknown = false)
public record NecesidadRequest(
		Long id,
		@NotBlank(message =  "La descripción de la necesidad es obligatoria y no puede estar vacía") String descripcion,
		Subcategoria subcategoria,
		List<BienPedido> bienesPedidos,
		Periodo periodo,
		@NotNull(message = "Debe especificar si es extraordinaria o no") boolean esExtraordinaria
) {
	public Long getNecesidadId(){
		return this.id;
	}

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
