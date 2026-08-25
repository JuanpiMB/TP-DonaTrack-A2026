package ar.edu.utn.frba.dds.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionParaLogisticaEventoDTO;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionParaLogistica;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublicadorDonacionParaLogistica implements PublicadorDonacionParaLogistica {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private static final String ROUTING_KEY_LOGISTICA = "logistica.donacion.asignada";

    public RabbitPublicadorDonacionParaLogistica(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.rabbit.exchange}") String exchange
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    public void publicar(DonacionParaLogisticaEventoDTO evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento de logística no puede ser null");
        }

        rabbitTemplate.convertAndSend(exchange, ROUTING_KEY_LOGISTICA, evento);

        System.out.println(
                "[RABBITMQ] Evento de Logística publicado. routingKey="
                        + ROUTING_KEY_LOGISTICA
                        + ", idDonacion="
                        + evento.getIdDonacionResultante()
        );
    }
}