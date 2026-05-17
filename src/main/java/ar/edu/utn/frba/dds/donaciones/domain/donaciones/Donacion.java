package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Donacion {

    private Long id;
    private String donante;
    private List<itemDonacion> itemsAdonar;
    private String descripcionGeneralM;


    //---------------------- CONSTRUCTOR ------------------------
    public Donacion(List<itemDonacion> itemsAdonar, String idDonante){
        this.itemsAdonar = itemsAdonar;
        this.donante = idDonante;
    }

}
