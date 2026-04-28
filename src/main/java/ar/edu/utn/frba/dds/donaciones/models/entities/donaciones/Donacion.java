package ar.edu.utn.frba.dds.donaciones.models.entities.donaciones;

import ar.edu.utn.frba.dds.donaciones.models.entities.donantes.Donante;

import java.util.List;

public class Donacion {

    private Donante donanteAsociado;
    private List<itemDonacion> itemsAdonar;
    private String descripcionGeneralM;


    //---------------------- CONSTRUCTOR ------------------------
    public Donacion(List<itemDonacion> itemsAdonar) {
        this.itemsAdonar = itemsAdonar;
    }


    //----------------------- GETTERS Y SETTERS -----------------------------

    public Donante getDonanteAsociado() {
        return donanteAsociado;
    }

    public void setDonanteAsociado(Donante donanteAsociado) {
        this.donanteAsociado = donanteAsociado;
    }

    public List<itemDonacion> getItemsAdonar() {
        return itemsAdonar;
    }

    public void setItemsAdonar(List<itemDonacion> itemsAdonar) {
        this.itemsAdonar = itemsAdonar;
    }

    public String getDescripcionGeneralM() {
        return descripcionGeneralM;
    }

    public void setDescripcionGeneralM(String descripcionGeneralM) {
        this.descripcionGeneralM = descripcionGeneralM;
    }
}
