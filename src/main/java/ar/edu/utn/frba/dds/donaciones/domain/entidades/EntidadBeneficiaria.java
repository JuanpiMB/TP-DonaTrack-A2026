package ar.edu.utn.frba.dds.donaciones.domain.entidades;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import java.util.List;

public class EntidadBeneficiaria {

    private String razonSocial;
    private List<Representante> representantes;
    private String descripcionGeneral;

    //------------------------------------- GETTERS Y SETTERS ---------------------------

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getDescripcionGeneral() {
        return descripcionGeneral;
    }

    public void setDescripcionGeneral(String descripcionGeneral) {
        this.descripcionGeneral = descripcionGeneral;
    }
}


