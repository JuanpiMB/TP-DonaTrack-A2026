package ar.edu.utn.frba.dds.donaciones.messaging;
import ar.edu.utn.frba.dds.common.eventos.DonacionRegistradaEventoDTO;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionRegistradaParaIncentivos;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublicadorDonacionRegistradaParaIncentivos implements PublicadorDonacionRegistradaParaIncentivos {
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public RabbitPublicadorDonacionRegistradaParaIncentivos(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.rabbit.exchange}") String exchange,
            @Value("${donatrack.rabbit.routing.incentivos-registrada}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }
    @Override
    public void publicar(DonacionRegistradaEventoDTO evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento de incentivos no puede ser null");
        }

        rabbitTemplate.convertAndSend(exchange, routingKey, evento);

        System.out.println(
                "[RABBITMQ] Donacion Registrada publicada. routingKey="
                        + routingKey
                        + ", idDonacion="
                        + evento.getDonacionId()
        );
    }
}
