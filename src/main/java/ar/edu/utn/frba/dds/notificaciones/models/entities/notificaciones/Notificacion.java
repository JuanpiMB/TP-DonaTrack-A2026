package ar.edu.utn.frba.dds.notificaciones.models.entities.notificaciones;


import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.MedioDeNotificacion;

public class Notificacion {
    private Destinatario destinatario;
    private String mensaje;
    private Boolean completada;
    private MedioDeNotificacion medioElegido;

    //CONSTRUCTOR
    public Notificacion(Destinatario destinatario, String mensaje, MedioDeNotificacion medioElegido){
        this.destinatario = destinatario;
        this.mensaje = mensaje;
        this.medioElegido = medioElegido;
        this.completada = false;
    }

    public void marcarComoCompletada(){
        this.completada = true;
    }

    // HAGO LOS SETTERS PARA PODER ACCEDER A ESTOS CAMPOS DESDE ServiceNotificator
    public Destinatario getDestinatario() {
        return destinatario;
    }

    public String getMensaje() {
        return mensaje;
    }

    public MedioDeNotificacion getMedioElegido() {
        return medioElegido;
    }

    public Boolean estaCompletada() {
        return completada;
    }

}
