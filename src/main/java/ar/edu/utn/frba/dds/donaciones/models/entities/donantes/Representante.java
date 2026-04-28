package ar.edu.utn.frba.dds.donaciones.models.entities.donantes;

import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.PerfilDeContacto;

public class Representante {

    private Persona datos;
    private PerfilDeContacto medioContacto;

    //------------------------------------- GETTERS Y SETTERS ---------------------------

    public Persona getDatos() {
        return datos;
    }

    public void setDatos(Persona datos) {
        this.datos = datos;
    }

    public PerfilDeContacto getMedioContacto() {
        return medioContacto;
    }

    public void setMedioContacto(PerfilDeContacto medioContacto) {
        this.medioContacto = medioContacto;
    }
}



