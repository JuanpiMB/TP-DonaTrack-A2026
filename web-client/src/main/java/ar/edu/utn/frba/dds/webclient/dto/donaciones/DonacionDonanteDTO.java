package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.time.LocalDate;
import java.util.UUID;
import lombok.Data;

@Data
public class DonacionDonanteDTO {
	UUID idResultante;
	String categoria;
	String subcategoria;
	String descripcion;
	Integer cantidad;
	String unidad;
	Boolean esUsado;
	String estado;
	UUID idEntidad;
	String entidad;
	LocalDate fechaDonacion;
}
