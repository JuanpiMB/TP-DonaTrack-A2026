package ar.edu.utn.frba.dds.donaciones.models.entities.categoriaDonacion;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Subcategoria {

    private String nombre;
    private Categoria categoria;

}
