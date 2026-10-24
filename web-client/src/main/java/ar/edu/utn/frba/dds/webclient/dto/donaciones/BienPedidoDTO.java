package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.UUID;
import lombok.Data;

@Data
public class BienPedidoDTO {
	@JsonProperty("id_bien_pedido")
	private UUID idBienPedido;
	private BienDTO bienSolicitado;
	private Integer cantidadSolicitada;
	private Integer cantidadCubierta;

	@JsonIgnore
	public int getPorcentajeCobertura() {
		if (cantidadSolicitada == null || cantidadSolicitada <= 0) {
			return 0;
		}
		int cubierta = cantidadCubierta != null ? cantidadCubierta : 0;
		return Math.min(100, cubierta * 100 / cantidadSolicitada);
	}

}