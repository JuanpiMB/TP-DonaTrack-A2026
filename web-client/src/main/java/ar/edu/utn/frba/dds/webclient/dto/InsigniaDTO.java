package ar.edu.utn.frba.dds.webclient.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class InsigniaDTO {
	private String insigniaId;
	private String nombre;
	private String descripcion;
	private LocalDateTime fechaObtencion;
	private boolean esVisible;
}
