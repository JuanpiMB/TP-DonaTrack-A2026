package ar.edu.utn.frba.dds.donaciones.domain.necesidades;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.itemDonacion;

import java.util.List;

public class NecesidadExtraordinaria extends Necesidad {

    private Integer cantidadDonada;

    //---------------------- CONSTRUCTOR ------------------------

    public NecesidadExtraordinaria(List<itemDonacion> bienesPedidos) {
        super(bienesPedidos);
    }

}
