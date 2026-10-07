package ar.edu.utn.frba.dds.webclient.dto.incentivos;

import java.util.List;

import ar.edu.utn.frba.dds.webclient.dto.EntradaRankingDTO;
import lombok.Data;

@Data
public class RankingMensualDTO {
	private int mes;
	private int anio;
	private List<EntradaRankingDTO> entradas;
}
