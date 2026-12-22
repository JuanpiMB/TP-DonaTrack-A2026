
package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;
import lombok.Data;

@Data
public class SubcategoriaDTO {

	@JsonProperty("id_subcategoria")
	private UUID idSubcategoria;

	private String nombre;

	private CategoriaDTO categoria;
}
