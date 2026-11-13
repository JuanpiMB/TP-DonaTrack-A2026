package ar.edu.utn.frba.dds.webclient.dto.donaciones;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;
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
	private String motivo;

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	private LocalDate inicioPeriodoActual;

	@JsonIgnore
	public LocalDate getProximaRenovacion() {
		if (esExtraordinaria || periodo == null || inicioPeriodoActual == null) {
			return null;
		}
		return switch (periodo) {
			case "DIARIO" -> inicioPeriodoActual.plusDays(1);
			case "SEMANAL" -> inicioPeriodoActual.plusWeeks(1);
			case "MENSUAL" -> inicioPeriodoActual.plusMonths(1);
			case "ANUAL" -> inicioPeriodoActual.plusYears(1);
			default -> null;
		};
	}

	@JsonIgnore
	public boolean isSatisfecha() {
		return bienesPedidos != null && !bienesPedidos.isEmpty()
				&& bienesPedidos.stream().allMatch(bien ->
				bien.getCantidadSolicitada() != null
						&& bien.getCantidadCubierta() != null
						&& bien.getCantidadCubierta() >= bien.getCantidadSolicitada());
	}

}
