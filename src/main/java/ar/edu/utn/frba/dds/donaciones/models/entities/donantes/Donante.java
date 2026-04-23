package ar.edu.utn.frba.dds.donaciones.models.entities.donantes;

import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.PerfilDeContacto;

public abstract class Donante {
    private PerfilDeContacto contacto;

    public Donante(PerfilDeContacto contacto){
        this.contacto = contacto;
    }

    public PerfilDeContacto obtenerContacto() {
        return contacto;
    }

    public void recibirNotificacion(String mensaje) {
        MedioDeContacto contactoPredeterminado = this.contacto.obtenerMedioDeContactoPredeterminado();
        contactoPredeterminado.notificar(mensaje);
    }
};
