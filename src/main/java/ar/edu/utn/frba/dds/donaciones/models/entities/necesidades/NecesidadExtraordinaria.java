package ar.edu.utn.frba.dds.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.itemDonacion;

import java.util.List;

public class NecesidadExtraordinaria extends Necesidad {

    private Integer cantidadDonada;

    //---------------------- CONSTRUCTOR ------------------------

    public NecesidadExtraordinaria(List<itemDonacion> bienesPedidos) {
        super(bienesPedidos);
    }

}
