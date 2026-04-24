package ar.edu.utn.frba.dds.notificaciones.models.entities.notificaciones;


import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.MedioDeNotificacion;

public class ServiceNotificator {
    public void enviarNotificacion (Notificacion notificacion){
        //busco el medio que tiene cargado
        MedioDeNotificacion medio = notificacion.getMedioElegido();
        //ejecuto la simulacion de envio por ese medio
        medio.notificar(notificacion.getDestinatario(), notificacion.getMensaje());
        //despues la marco como completada
        notificacion.marcarComoCompletada();
    }
}
