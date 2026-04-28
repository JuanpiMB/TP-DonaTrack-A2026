package ar.edu.utn.frba.dds.donaciones.models.entities.necesidades;

import ar.edu.utn.frba.dds.donaciones.models.entities.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.itemDonacion;

import java.util.List;

public abstract class Necesidad {

    private String descripcion;
    private Subcategoria subcategoria;
    private List<itemDonacion> bienesPedidos;
    private Integer cantidadSolicitada;


    //----------------------------- CONSTRUCTOR ------------------------------

    public Necesidad(List<itemDonacion> bienesPedidos) {
        this.bienesPedidos = bienesPedidos;
    }


    //------------------------- GETTERS Y SETTERS --------------------------------

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getCantidadSolicitada() {
        return cantidadSolicitada;
    }

    public void setCantidadSolicitada(Integer cantidadSolicitada) {
        this.cantidadSolicitada = cantidadSolicitada;
    }

    public Subcategoria getSubcategoria() {
        return subcategoria;
    }

    public void setSubcategoria(Subcategoria subcategoria) {
        this.subcategoria = subcategoria;
    }

    public List<itemDonacion> getBienesPedidos() {
        return bienesPedidos;
    }

    public void setBienesPedidos(List<itemDonacion> bienesPedidos) {
        this.bienesPedidos = bienesPedidos;
    }

    //----------------------------- METODOS ------------------------------

    //PUEDE SER UN METODO QUE LO RESUELVE LA PROPIA NECESIDAD, O HACER estaSatisfecha COMO ATRIBUTO Y QUE OTRA CLASE
    //LO EVALÚE Y LA MODIFIQUE.
    public boolean estaSatisfecha(){
        return bienesPedidos.size() >= cantidadSolicitada;
    }

}
