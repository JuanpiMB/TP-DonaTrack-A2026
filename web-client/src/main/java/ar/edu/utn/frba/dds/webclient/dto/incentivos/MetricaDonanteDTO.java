package ar.edu.utn.frba.dds.webclient.dto.incentivos;

import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class MetricaDonanteDTO {
	private UUID donanteId;
	private int totalHistorico;
	private int totalPeriodoActual;
	private int organizacionesAyudadas;
	private int posicionRanking;
	private List<MetricaPorPeriodoDTO> historicoPorPeriodo;

	public int getTopeDonaciones() {
		if (historicoPorPeriodo == null) {
			return 1;
		}
		return Math.max(1, historicoPorPeriodo.stream()
				.mapToInt(MetricaPorPeriodoDTO::getTotalDonaciones)
				.max()
				.orElse(1));
	}
}
