package ar.edu.utn.frba.dds.webclient.dto;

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
}
