package ar.edu.utn.frba.dds.logistica.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionParaLogisticaEventoDTO;
import ar.edu.utn.frba.dds.logistica.domain.DonacionAsignadaLogistica;
import ar.edu.utn.frba.dds.logistica.repositories.DonacionesAsignadasStore;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DonacionAsignadaConsumer {

	private final DonacionesAsignadasStore store;

	public DonacionAsignadaConsumer(DonacionesAsignadasStore store) {
		this.store = store;
	}

	@RabbitListener(queues = "${donatrack.rabbit.logistica.queue}")
	public void recibir(DonacionParaLogisticaEventoDTO evento) {
		validarEvento(evento);

		store.guardar(new DonacionAsignadaLogistica(
				evento.getIdDonacionResultante(),
				evento.getDescripcionBien(),
				evento.getCantidad(),
				evento.getPesoTotalKg(),
				evento.getVolumenTotalM3(),
				evento.getEntidadId(),
				evento.getEntidadRazonSocial(),
				evento.getDireccionEntidad(),
				evento.getLatitudEntidad(),
				evento.getLongitudEntidad(),
				evento.getEntidadDestinatario(),
				evento.getDonanteId(),
				evento.getDonanteDestinatario()
		));

		System.out.println("[RABBITMQ] Donación asignada recibida. idDonacionResultante="
				+ evento.getIdDonacionResultante());
	}

	private void validarEvento(DonacionParaLogisticaEventoDTO evento) {
		if (evento == null) {
			throw new IllegalArgumentException("El evento de donación asignada no puede ser null");
		}

		if (evento.getIdDonacionResultante() == null) {
			throw new IllegalArgumentException("El evento debe tener idDonacionResultante");
		}
	}
}