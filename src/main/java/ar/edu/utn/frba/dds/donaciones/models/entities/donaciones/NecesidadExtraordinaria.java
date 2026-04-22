package ar.edu.utn.frba.dds.donaciones.models.entities.donaciones;

import java.util.List;

public class NecesidadExtraordinaria extends Necesidad  {
    private Integer cantidadDonada;

    public NecesidadExtraordinaria(List<itemDonacion> bienesPedidos) {
        super(bienesPedidos);
    }
}
