package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class DonacionResultanteDTO {
    @JsonProperty("id_donacion_resultante")
    private UUID id;
    private String estado;
    private Boolean esUsado;
    private SubcategoriaDTO subcategoria;
    private BienADonarDTO bienADonar;
    private List<HistorialEstadoDTO> historialEstados;
}
