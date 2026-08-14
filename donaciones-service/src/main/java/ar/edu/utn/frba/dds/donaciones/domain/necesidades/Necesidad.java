package ar.edu.utn.frba.dds.donaciones.domain.necesidades;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;
import lombok.Data;

import java.util.List;

@Data
public class Necesidad {
    private Long id;
    private Long idEntidad;
    private String descripcion;
    private Subcategoria subcategoria;
    private List<BienPedido> bienesPedidos;
    private Periodo periodo;
    private boolean esExtraordinaria;

    //----------------------------- METODOS ------------------------------

    public boolean estaSatisfecha(){
        return true;
    }

}
