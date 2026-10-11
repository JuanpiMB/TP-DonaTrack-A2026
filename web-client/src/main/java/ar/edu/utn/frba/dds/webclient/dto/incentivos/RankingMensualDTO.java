package ar.edu.utn.frba.dds.webclient.dto.incentivos;

import java.util.List;

import lombok.Data;

@Data
public class RankingMensualDTO {
	private int mes;
	private int anio;
	private List<EntradaRankingDTO> entradas;
}
