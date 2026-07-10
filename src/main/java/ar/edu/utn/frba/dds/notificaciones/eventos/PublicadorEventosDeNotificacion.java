package ar.edu.utn.frba.dds.notificaciones.eventos;

public interface PublicadorEventosDeNotificacion {

    void publicar(String routingKey, EventoNotificacionDTO evento);

    void publicarEventoDeDonaciones(String nombreEvento, EventoNotificacionDTO evento);

    void publicarEventoDeIncentivos(String nombreEvento, EventoNotificacionDTO evento);

    void publicarEventoDeLogistica(String nombreEvento, EventoNotificacionDTO evento);

}
