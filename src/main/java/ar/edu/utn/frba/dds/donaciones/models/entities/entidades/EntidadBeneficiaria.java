package ar.edu.utn.frba.dds.donaciones.models.entities.entidades;

import ar.edu.utn.frba.dds.donaciones.models.entities.donaciones.itemDonacion;

import java.util.List;

public class EntidadBeneficiaria {
    private String razonSocial;
    private List<itemDonacion> itemsADonar;
    private String descripcionGeneral;

    public EntidadBeneficiaria(List<itemDonacion> itemsADonar) {
        this.itemsADonar = itemsADonar;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public List<itemDonacion> getItemsADonar() {
        return itemsADonar;
    }

    public void setItemsADonar(List<itemDonacion> itemsADonar) {
        this.itemsADonar = itemsADonar;
    }

    public String getDescripcionGeneral() {
        return descripcionGeneral;
    }

    public void setDescripcionGeneral(String descripcionGeneral) {
        this.descripcionGeneral = descripcionGeneral;
    }
}


