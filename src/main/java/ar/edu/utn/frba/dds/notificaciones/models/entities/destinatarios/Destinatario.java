package ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios;

import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.MedioDeNotificacion;

public class Destinatario {
    private String nombre;
    private String email;
    private String telefono;
    private MedioDeNotificacion medioPreferido;

    //CONSTRUCTOR
    public Destinatario(String nombre, String email, String telefono, MedioDeNotificacion medioPreferido){
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.medioPreferido = medioPreferido;
    }

    // PONGO GETTERS PARA PODER USARLOS EN MedioDeNotificacion
    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public MedioDeNotificacion getMedioPreferido() {
        return medioPreferido;
    }
}
