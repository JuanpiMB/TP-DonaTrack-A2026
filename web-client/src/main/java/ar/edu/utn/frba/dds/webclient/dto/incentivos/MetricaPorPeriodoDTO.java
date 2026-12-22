package ar.edu.utn.frba.dds.webclient.dto.incentivos;

import lombok.Data;

@Data
public class MetricaPorPeriodoDTO {
	private int mes;
	private int anio;
	private int totalDonaciones;
	private int totalBienes;
}
