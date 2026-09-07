package ar.edu.utn.frba.dds.logistica.messaging;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


@Service
public class RabbitPublicadorCambioEstadoDonacion implements PublicadorCambioEstadoDonacion {

	private final RabbitTemplate rabbitTemplate;
	private final String exchange;
	private static final String ROUTING_KEY_DONACIONES = "donaciones.donacion.cambio-estado";

	public RabbitPublicadorCambioEstadoDonacion(
			RabbitTemplate rabbitTemplate,
			@Value("${donatrack.rabbit.exchange}") String exchange){
		this.rabbitTemplate = rabbitTemplate;
		this.exchange = exchange;
	}

	@Override
	public void publicar(CambioEstadoDonacionEventoDTO evento) {
		if (evento == null) {
			throw new IllegalArgumentException("El evento de cambio de estado no puede ser null");
		}
		rabbitTemplate.convertAndSend(exchange, ROUTING_KEY_DONACIONES, evento);

		System.out.println("Cambio de estado Publicado. routingKey="
				+ ROUTING_KEY_DONACIONES
				+ ", idDonacionResultante=" + evento.getIdDonacionResultante()
				+ ", nuevoEstado=" + evento.getNuevoEstado()
				+ ", motivo=" + evento.getMotivo());
	}
}
