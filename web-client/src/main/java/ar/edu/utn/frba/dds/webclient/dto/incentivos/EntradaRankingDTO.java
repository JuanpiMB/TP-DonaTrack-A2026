package ar.edu.utn.frba.dds.webclient.dto.incentivos;

import java.util.UUID;
import lombok.Data;

@Data
public class EntradaRankingDTO {
	private int posicion;
	private UUID donanteId;
	private int cantidadMisionesCumplidas;
	private boolean destacado;
}
