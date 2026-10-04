package ar.edu.utn.frba.dds.donaciones.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionAsignadaParaIncentivos;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublicadorDonacionAsignadaParaIncentivos implements PublicadorDonacionAsignadaParaIncentivos{
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public RabbitPublicadorDonacionAsignadaParaIncentivos(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.rabbit.exchange}") String exchange,
            @Value("${donatrack.rabbit.routing.incentivos-asignada}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }
    @Override
    public void publicar(DonacionAsignadaEventoDTO evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento de incentivos no puede ser null");
        }

        rabbitTemplate.convertAndSend(exchange, routingKey, evento);

        System.out.println(
                "[RABBITMQ] Evento de Incentivos publicado. routingKey="
                        + routingKey
                        + ", idDonacion="
                        + evento.getDonacionId()
        );
    }
}
