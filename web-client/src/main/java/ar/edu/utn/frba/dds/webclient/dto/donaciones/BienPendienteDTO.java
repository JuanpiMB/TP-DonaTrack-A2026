package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.time.LocalDate;
import lombok.Data;

@Data
public class BienPendienteDTO {
	private String descripcion;
	private String categoria;
	private String subcategoria;
	private Integer cantidad;
	private String unidad;
	private Boolean esUsado;
	private LocalDate fechaDeVencimiento;
	private String foto;
}
