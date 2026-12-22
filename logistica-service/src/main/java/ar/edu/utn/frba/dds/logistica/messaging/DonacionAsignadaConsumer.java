package ar.edu.utn.frba.dds.logistica.messaging;

import ar.edu.utn.frba.dds.common.eventos.DonacionParaLogisticaEventoDTO;
import ar.edu.utn.frba.dds.logistica.domain.donacion.DonacionAsignadaLogistica;
import ar.edu.utn.frba.dds.logistica.repositories.DonacionAsignadaRepository;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DonacionAsignadaConsumer {

    private final DonacionAsignadaRepository donacionAsignadaRepository;

    public DonacionAsignadaConsumer(DonacionAsignadaRepository donacionAsignadaRepository) {
        this.donacionAsignadaRepository = donacionAsignadaRepository;
    }

    @RabbitListener(queues = "${donatrack.rabbit.logistica.asignada.queue}")
    public void recibir(DonacionParaLogisticaEventoDTO evento) {
        validarEvento(evento);

        // Reentrega del mismo evento: no pisar el documento, porque volvería a PENDIENTE y se replanificaría
        if (donacionAsignadaRepository.existe(evento.getIdDonacionResultante())) {
            var existente = donacionAsignadaRepository.buscarPorId(evento.getIdDonacionResultante());
            if(existente.isPresent() && (existente.get().estaPendiente() || existente.get().estaEnPlanificacion())){
                System.out.println("[RABBITMQ] Donación asignada ya en curso, se ignora. idDonacionResultante="
                + evento.getIdDonacionResultante());
            }
            return;
        }

        donacionAsignadaRepository.guardar(new DonacionAsignadaLogistica(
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
        // Un evento sin id no se puede planificar ni reintentar con éxito: va a la DLQ para revisión
        if (evento == null || evento.getIdDonacionResultante() == null) {
            throw new AmqpRejectAndDontRequeueException(
                    "Evento de donación asignada incompleto: " + evento);
        }
    }
}
