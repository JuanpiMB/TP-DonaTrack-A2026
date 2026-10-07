package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;
import lombok.Data;

@Data
public class BienPedidoDTO {
	@JsonProperty("id_bien_pedido")
	private UUID idBienPedido;
	private BienDTO bienSolicitado;
	private Integer cantidadSolicitada;
	private Integer cantidadCubierta;
}