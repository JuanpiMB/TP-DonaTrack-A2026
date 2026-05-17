package ar.edu.utn.frba.dds.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.dds.donaciones.models.entities.categoriaDonacion.Subcategoria;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Bien {

    private String descripcion;
    private String unidad;
    private Subcategoria subcategoria;
    private String foto;
    private Boolean esPerecedero;

}
