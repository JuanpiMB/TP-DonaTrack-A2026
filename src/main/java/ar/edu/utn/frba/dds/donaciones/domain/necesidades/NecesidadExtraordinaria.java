package ar.edu.utn.frba.dds.donaciones.domain.necesidades;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.ItemDonacion;

import java.util.List;

public class NecesidadExtraordinaria extends Necesidad {

    private Integer cantidadDonada;

    //---------------------- CONSTRUCTOR ------------------------

    public NecesidadExtraordinaria(List<ItemDonacion> bienesPedidos) {
        super(bienesPedidos);
    }

}
