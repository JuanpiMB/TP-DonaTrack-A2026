package ar.edu.utn.frba.dds.messaging;
import ar.edu.utn.frba.dds.common.eventos.DonacionRegistradaEventoDTO;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionRegistradaParaIncentivos;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublicadorDonacionRegistradaParaIncentivos implements PublicadorDonacionRegistradaParaIncentivos {
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private static final String ROUTING_KEY_INCENTIVOS = "integracion.incentivos.donacion.registrada";

    public RabbitPublicadorDonacionRegistradaParaIncentivos(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.rabbit.exchange}") String exchange
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }
    @Override
    public void publicar(DonacionRegistradaEventoDTO evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento de incentivos no puede ser null");
        }

        rabbitTemplate.convertAndSend(exchange, ROUTING_KEY_INCENTIVOS, evento);

        System.out.println(
                "[RABBITMQ] Donacion Registrada publicada. routingKey="
                        + ROUTING_KEY_INCENTIVOS
                        + ", idDonacion="
                        + evento.getDonacionId()
        );
    }
}
