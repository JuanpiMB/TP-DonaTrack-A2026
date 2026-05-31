package ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
public class Subcategoria {

    private String nombre;
    private Categoria categoria;

}
