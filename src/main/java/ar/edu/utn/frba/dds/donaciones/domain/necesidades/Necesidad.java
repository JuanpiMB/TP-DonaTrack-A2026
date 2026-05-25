package ar.edu.utn.frba.dds.donaciones.domain.necesidades;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.ItemDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;
import lombok.Data;

import java.util.List;

@Data
public abstract class Necesidad {

    private String descripcion;
    private Subcategoria subcategoria;
    private List<ItemDonacion> bienesPedidos;
    private Integer cantidadSolicitada;
    private Periodo periodo;
    private boolean esExtraordinaria;


    //----------------------------- CONSTRUCTOR ------------------------------

    public Necesidad(List<ItemDonacion> bienesPedidos) {
        this.bienesPedidos = bienesPedidos;
    }

    //----------------------------- METODOS ------------------------------

    //PUEDE SER UN METODO QUE LO RESUELVE LA PROPIA NECESIDAD, O HACER estaSatisfecha COMO ATRIBUTO Y QUE OTRA CLASE
    //LO EVALÚE Y LA MODIFIQUE.
    public boolean estaSatisfecha(){
        return bienesPedidos.size() >= cantidadSolicitada;
    }

}
