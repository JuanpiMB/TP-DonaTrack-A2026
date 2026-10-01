package ar.edu.utn.frba.dds.logistica.messaging;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import ar.edu.utn.frba.dds.common.eventos.DonacionRegistradaEventoDTO;
import ar.edu.utn.frba.dds.logistica.pubs.PublicadorCambioEstadoDonacion;
import org.apache.coyote.BadRequestException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class RabbitPublicadorCambioEstadoDonacion implements PublicadorCambioEstadoDonacion {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public RabbitPublicadorCambioEstadoDonacion(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.rabbit.exchange}") String exchange,
            @Value("${donatrack.rabbit.routing.donaciones-estado}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }
    @Override
    public void publicar(CambioEstadoDonacionEventoDTO evento){
        if (evento == null) {
            throw new IllegalArgumentException("El cambio de estado de donacion no puede ser null");
        }

        if(evento.getIdDonacionResultante() == null || evento.getNuevoEstado() == null){
            throw new IllegalArgumentException("El id de donacion o el estado no puede ser null");
        }

        rabbitTemplate.convertAndSend(exchange, routingKey, evento);

        System.out.println(
                "[RABBITMQ] Publicando cambio de estado de donacion. routingKey="
                        + routingKey
                        + ", idDonacion="
                        + evento.getIdDonacionResultante()
                        + ", nuevoEstado="
                        + evento.getNuevoEstado()
        );
    }

}
