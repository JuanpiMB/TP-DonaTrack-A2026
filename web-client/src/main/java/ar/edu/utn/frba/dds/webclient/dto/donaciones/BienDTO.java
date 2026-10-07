package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import lombok.Data;

@Data
public class BienDTO {
	private String descripcion;
	private String unidad;
	private SubcategoriaDTO subcategoria;
	private String foto;
	private Boolean esPerecedero;
	private Double pesoKg;
	private Double volumenM3;
}