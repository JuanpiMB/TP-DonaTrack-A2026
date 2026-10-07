package ar.edu.utn.frba.dds.webclient.dto.donaciones;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class NecesidadDTO {
	@JsonProperty("id_necesidad")
	private UUID idNecesidad;
	private String descripcion;
	private SubcategoriaDTO subcategoria;
	private List<BienPedidoDTO> bienesPedidos;
	private String periodo;
	private boolean esExtraordinaria;
}
