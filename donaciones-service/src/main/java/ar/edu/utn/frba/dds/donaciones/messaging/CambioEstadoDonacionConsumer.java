package ar.edu.utn.frba.dds.donaciones.messaging;

import ar.edu.utn.frba.dds.common.eventos.CambioEstadoDonacionEventoDTO;
import ar.edu.utn.frba.dds.donaciones.services.DonacionService;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CambioEstadoDonacionConsumer {

    private final DonacionService donacionService;

    public CambioEstadoDonacionConsumer(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @RabbitListener(queues = "${donatrack.rabbit.donaciones.estado.queue}")
    public void recibir(CambioEstadoDonacionEventoDTO evento) {
        validarEvento(evento);

        try {
            // idUsuario null: el cambio lo origina Logística, no una persona; el motivo lo deja en el historial
            donacionService.aplicarCambioEstado(
                    evento.getIdDonacionResultante(),
                    null,
                    evento.getNuevoEstado(),
                    evento.getMotivo());
        } catch (ResponseStatusException excepcion) {
            // Donación inexistente o transición inválida: reintentar no lo arregla, va a la DLQ para revisión
            throw new AmqpRejectAndDontRequeueException(
                    "No se pudo aplicar el cambio de estado. idDonacionResultante="
                            + evento.getIdDonacionResultante()
                            + ", nuevoEstado=" + evento.getNuevoEstado()
                            + ", causa=" + excepcion.getReason(),
                    excepcion);
        }

        System.out.println("[RABBITMQ] Cambio de estado aplicado. idDonacionResultante="
                + evento.getIdDonacionResultante()
                + ", nuevoEstado="
                + evento.getNuevoEstado());
    }

    private void validarEvento(CambioEstadoDonacionEventoDTO evento) {
        if (evento == null
                || evento.getIdDonacionResultante() == null
                || evento.getNuevoEstado() == null) {
            throw new AmqpRejectAndDontRequeueException(
                    "Evento de cambio de estado incompleto: " + evento);
        }
    }
}
