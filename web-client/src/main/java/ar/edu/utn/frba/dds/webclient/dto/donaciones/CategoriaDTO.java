package ar.edu.utn.frba.dds.webclient.dto.donaciones;


import java.util.List;
import lombok.Data;

@Data
public class CategoriaDTO {
	String nombre;
	List<SubcategoriaDTO> subcategorias;
}
