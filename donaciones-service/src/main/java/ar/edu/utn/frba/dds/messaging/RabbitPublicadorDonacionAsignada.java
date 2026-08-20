package ar.edu.utn.frba.dds.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionAsignada;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublicadorDonacionAsignada implements PublicadorDonacionAsignada {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private static final String ROUTING_KEY_INCENTIVOS = "incentivos.donacion.asignada";

    public RabbitPublicadorDonacionAsignada(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.rabbit.exchange}") String exchange
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    public void publicar(DonacionAsignadaEventoDTO evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento de donación asignada no puede ser null");
        }

        rabbitTemplate.convertAndSend(exchange, ROUTING_KEY_INCENTIVOS, evento);

        System.out.println(
                "[RABBITMQ] Evento de Incentivos publicado. routingKey="
                        + ROUTING_KEY_INCENTIVOS
                        + ", idDonante="
                        + evento.getDonanteId()
        );
    }
}
