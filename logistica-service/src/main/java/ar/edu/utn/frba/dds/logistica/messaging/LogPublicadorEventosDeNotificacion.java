package ar.edu.utn.frba.dds.logistica.messaging;

import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import org.springframework.stereotype.Component;

@Component
public class LogPublicadorEventosDeNotificacion implements PublicadorEventosDeNotificacion {

  private static final String PREFIJO_DONACIONES = "donaciones.";
  private static final String PREFIJO_INCENTIVOS = "incentivos.";
  private static final String PREFIJO_LOGISTICA = "logistica.";

  @Override
  public void publicar(String routingKey, EventoNotificacionDTO evento) {
    validarEvento(routingKey, evento);

    System.out.println(
        "[SIN RABBIT] Evento de notificación pendiente de publicar. routingKey="
            + routingKey
            + ", claveEvento="
            + evento.getClaveEvento()
    );
  }

  @Override
  public void publicarEventoDeDonaciones(String nombreEvento, EventoNotificacionDTO evento) {
    publicar(PREFIJO_DONACIONES + nombreEvento, evento);
  }

  @Override
  public void publicarEventoDeIncentivos(String nombreEvento, EventoNotificacionDTO evento) {
    publicar(PREFIJO_INCENTIVOS + nombreEvento, evento);
  }

  @Override
  public void publicarEventoDeLogistica(String nombreEvento, EventoNotificacionDTO evento) {
    publicar(PREFIJO_LOGISTICA + nombreEvento, evento);
  }

  private void validarEvento(String routingKey, EventoNotificacionDTO evento) {
    if (routingKey == null || routingKey.isBlank()) {
      throw new IllegalArgumentException("La routingKey no puede estar vacía");
    }

    if (evento == null) {
      throw new IllegalArgumentException("El evento de notificación no puede ser null");
    }

    if (evento.getClaveEvento() == null || evento.getClaveEvento().isBlank()) {
      throw new IllegalArgumentException("El evento debe tener una claveEvento");
    }

    if (evento.getDestinatario() == null) {
      throw new IllegalArgumentException("El evento debe tener un destinatario");
    }
  }
}
