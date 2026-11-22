package ar.edu.utn.frba.dds.autenticacion.listeners;

import ar.edu.utn.frba.dds.autenticacion.events.EnlaceRecuperacionGenerado;
import ar.edu.utn.frba.dds.autenticacion.events.RecuperacionCuentaGoogle;
import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class RecuperacionClaveListener {

  static final String EVENTO_ENLACE = "clave.recuperacion";
  static final String EVENTO_CUENTA_GOOGLE = "clave.recuperacion.google";

  private static final Logger log = LoggerFactory.getLogger(RecuperacionClaveListener.class);
  private static final String PREFIJO_AUTENTICACION = "autenticacion.";

  private final RabbitTemplate rabbitTemplate;
  private final String exchange;

  public RecuperacionClaveListener(RabbitTemplate rabbitTemplate,
                                   @Value("${donatrack.rabbit.exchange}") String exchange) {
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void enviarEnlace(EnlaceRecuperacionGenerado evento) {
    EventoNotificacionDTO aviso = new EventoNotificacionDTO(
        EVENTO_ENLACE, destinatario(evento.idUsuario(), evento.nombre(), evento.correo()));
    aviso.agregarDato("nombre", evento.nombre());
    aviso.agregarDato("enlace", evento.enlace());
    aviso.agregarDato("minutos", String.valueOf(evento.minutosVigencia()));
    publicar(aviso);
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void avisarCuentaGoogle(RecuperacionCuentaGoogle evento) {
    EventoNotificacionDTO aviso = new EventoNotificacionDTO(
        EVENTO_CUENTA_GOOGLE, destinatario(evento.idUsuario(), evento.nombre(), evento.correo()));
    aviso.agregarDato("nombre", evento.nombre());
    publicar(aviso);
  }

  private void publicar(EventoNotificacionDTO aviso) {
    try {
      rabbitTemplate.convertAndSend(exchange, PREFIJO_AUTENTICACION + aviso.getClaveEvento(),
          aviso);
    } catch (AmqpException e) {
      log.error("No se pudo encolar el aviso de recuperación de clave. tipo={}",
          e.getClass().getSimpleName());
    }
  }

  private static DestinatarioNotificacionDTO destinatario(UUID idUsuario, String nombre,
                                                          String correo) {
    return new DestinatarioNotificacionDTO(idUsuario, nombre, correo, null, null, "EMAIL");
  }
}
