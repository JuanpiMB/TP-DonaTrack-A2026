package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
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
