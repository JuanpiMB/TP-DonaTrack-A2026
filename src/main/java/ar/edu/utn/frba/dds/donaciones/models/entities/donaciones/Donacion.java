package ar.edu.utn.frba.dds.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.dds.donaciones.models.entities.donantes.Donante;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Donacion {

    private Long id;
    private Donante donanteAsociado;
    private List<itemDonacion> itemsAdonar;
    private String descripcionGeneralM;


    //---------------------- CONSTRUCTOR ------------------------
    public Donacion(List<itemDonacion> itemsAdonar) {
        this.itemsAdonar = itemsAdonar;
    }

}
