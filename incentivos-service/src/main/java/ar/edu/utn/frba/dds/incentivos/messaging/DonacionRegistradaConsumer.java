package ar.edu.utn.frba.dds.incentivos.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionRegistradaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.services.RegistroActividadService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DonacionRegistradaConsumer {

    private final RegistroActividadService registroActividadService;

    public DonacionRegistradaConsumer(RegistroActividadService registroActividadService) {
        this.registroActividadService = registroActividadService;
    }

    @RabbitListener(queues = "${donatrack.rabbit.incentivos.registrada.queue}")
    public void recibir(DonacionRegistradaEventoDTO evento) {
        System.out.println("[RABBITMQ] Donación registrada recibida. idDonacion="
                + evento.getDonacionId()
                + ", idDonante="
                + evento.getDonanteId()
                + ", items="
                + (evento.getItems() == null ? 0 : evento.getItems().size()));

        registroActividadService.registrarDonacion(evento);
    }
}
