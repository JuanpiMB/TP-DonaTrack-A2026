package ar.edu.utn.frba.dds.incentivos.messaging;

import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RabbitPublicadorEventosDeNotificacion implements PublicadorEventosDeNotificacion {

    private static final String PREFIJO_DONACIONES = "donaciones.";
    private static final String PREFIJO_INCENTIVOS = "incentivos.";
    private static final String PREFIJO_LOGISTICA = "logistica.";

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public RabbitPublicadorEventosDeNotificacion(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.rabbit.exchange}") String exchange
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    public void publicar(String routingKey, EventoNotificacionDTO evento) {
        validarEvento(routingKey, evento);

        rabbitTemplate.convertAndSend(exchange, routingKey, evento);

        System.out.println(
                "[RABBITMQ] Evento publicado. routingKey="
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
