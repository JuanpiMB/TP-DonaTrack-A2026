package ar.edu.utn.frba.dds.webclient.dto.incentivos;

import lombok.Data;

@Data
public class ProgresoMisionDTO {
	private String titulo;
	private String descripcion;
	private int objetivosActuales;
	private int objetivoMision;
	private int restante;
	private Double progresoActual;
	private boolean completada;
}
