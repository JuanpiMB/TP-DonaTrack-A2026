package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import lombok.Data;

@Data
public class BienPedido {
    private Bien bienSolicitado;
    private Integer cantidadSolicitada;
}
