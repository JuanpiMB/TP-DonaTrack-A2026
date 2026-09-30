package ar.edu.utn.frba.dds.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionAsignadaParaIncentivos;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublicadorDonacionAsignadaParaIncentivos implements PublicadorDonacionAsignadaParaIncentivos{
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private static final String ROUTING_KEY_INCENTIVOS = "integracion.incentivos.donacion.asignada";

    public RabbitPublicadorDonacionAsignadaParaIncentivos(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.rabbit.exchange}") String exchange
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }
    @Override
    public void publicar(DonacionAsignadaEventoDTO evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento de incentivos no puede ser null");
        }

        rabbitTemplate.convertAndSend(exchange, ROUTING_KEY_INCENTIVOS, evento);

        System.out.println(
                "[RABBITMQ] Evento de Incentivos publicado. routingKey="
                        + ROUTING_KEY_INCENTIVOS
                        + ", idDonacion="
                        + evento.getDonacionId()
        );
    }
}
