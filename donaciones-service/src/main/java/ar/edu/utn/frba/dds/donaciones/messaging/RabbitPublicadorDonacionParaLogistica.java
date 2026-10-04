package ar.edu.utn.frba.dds.donaciones.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionParaLogisticaEventoDTO;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionParaLogistica;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublicadorDonacionParaLogistica implements PublicadorDonacionParaLogistica {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public RabbitPublicadorDonacionParaLogistica(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.rabbit.exchange}") String exchange,
            @Value("${donatrack.rabbit.routing.logistica-entrantes}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Override
    public void publicar(DonacionParaLogisticaEventoDTO evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento de logística no puede ser null");
        }

        rabbitTemplate.convertAndSend(exchange, routingKey, evento);

        System.out.println(
                "[RABBITMQ] Evento de Logística publicado. routingKey="
                        + routingKey
                        + ", idDonacion="
                        + evento.getIdDonacionResultante()
        );
    }
}