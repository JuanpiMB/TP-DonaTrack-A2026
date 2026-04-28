package ar.edu.utn.frba.dds.donaciones.models.entities.donantes;

import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.PerfilDeContacto;

public abstract class Donante {

    private PerfilDeContacto contacto;

    //---------------------- CONSTRUCTOR ------------------------

    public Donante(PerfilDeContacto contacto){
        this.contacto = contacto;
    }

    //------------------------------------- GETTERS Y SETTERS ---------------------------

    public PerfilDeContacto getContacto() {
        return contacto;
    }

    //----------------------------- METODOS ------------------------------

    public void recibirNotificacion(String mensaje) {
        MedioDeContacto contactoPredeterminado = this.contacto.getContactoPredeterminado();
        contactoPredeterminado.notificar(mensaje);
    }
};
