package ar.edu.utn.frba.dds.incentivos.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.services.RegistroActividadService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DonacionAsignadaConsumer {

    private final RegistroActividadService registroActividadService;

    public DonacionAsignadaConsumer(RegistroActividadService registroActividadService) {
        this.registroActividadService = registroActividadService;
    }

    @RabbitListener(queues = "${donatrack.rabbit.incentivos.asignada.queue}")
    public void recibir(DonacionAsignadaEventoDTO evento) {
        registroActividadService.registrar(evento);

        System.out.println("[RABBITMQ] Donación asignada recibida. idDonacion="
                + evento.getDonacionId()
                + ", idDonante="
                + evento.getDonanteId());
    }
}
