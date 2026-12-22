
package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class CategoriaDTO {

    @JsonProperty("id_categoria")
    private UUID idCategoria;

    private String nombre;

    private List<SubcategoriaDTO> subcategorias;
}
