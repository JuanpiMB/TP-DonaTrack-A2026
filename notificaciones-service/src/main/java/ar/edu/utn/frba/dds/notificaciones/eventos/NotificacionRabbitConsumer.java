package ar.edu.utn.frba.dds.notificaciones.eventos;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.notificaciones.domain.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.domain.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.repositories.DestinatarioRepository;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class NotificacionRabbitConsumer {

    private final NotificacionService notificacionService;
    private final DestinatarioRepository destinatarioRepository;

    public NotificacionRabbitConsumer(
            NotificacionService notificacionService,
            DestinatarioRepository destinatarioRepository
    ) {
        this.notificacionService = notificacionService;
        this.destinatarioRepository = destinatarioRepository;
    }

    @RabbitListener(
            queues = "${donatrack.rabbit.notificaciones.queue}",
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void consumir(EventoNotificacionDTO evento) {
        try {
            validarEvento(evento);

            Destinatario destinatario =
                    convertirDestinatario(evento.getDestinatario());

            TipoContacto medio =
                    resolverMedio(evento.getDestinatario());

            Notificacion notificacion = notificacionService.procesarYEnviar(
                    destinatario,
                    medio,
                    evento.getClaveEvento(),
                    evento.getDatosEvento()
            );

            System.out.println(
                    "[RABBITMQ] Evento consumido correctamente. claveEvento="
                            + evento.getClaveEvento()
                            + ", medio="
                            + medio
                            + ", estadoNotificacion="
                            + notificacion.getEstado()
            );

        } catch (Exception e) {
            System.err.println(
                    "[RABBITMQ] Error procesando evento de notificación. tipo="
                            + e.getClass().getSimpleName()
            );

            /*
             * Al lanzar esta excepción, evitamos que el mensaje vuelva infinitamente
             * a la misma cola. RabbitMQ lo deriva a la Dead Letter Queue configurada.
             */
            throw new AmqpRejectAndDontRequeueException(
                    "No se pudo procesar el evento de notificación. tipo=" + e.getClass().getSimpleName()
            );
        }
    }

    private void validarEvento(EventoNotificacionDTO evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento recibido es null");
        }

        if (evento.getClaveEvento() == null
                || evento.getClaveEvento().isBlank()) {
            throw new IllegalArgumentException(
                    "El evento no tiene claveEvento"
            );
        }

        if (evento.getDestinatario() == null) {
            throw new IllegalArgumentException(
                    "El evento no tiene destinatario"
            );
        }

        if (evento.getDestinatario().getId() == null) {
            throw new IllegalArgumentException(
                    "El destinatario no tiene id"
            );
        }
    }

    private Destinatario convertirDestinatario(
            DestinatarioNotificacionDTO destinatarioDto
    ) {
        TipoContacto medio = resolverMedio(destinatarioDto);
        String contacto = resolverContacto(destinatarioDto, medio);

        Contacto contactoPreferido = new Contacto(
                contacto,
                medio
        );

        Destinatario destinatario = destinatarioRepository
                .findById(destinatarioDto.getId())
                .orElseGet(() -> new Destinatario(
                        destinatarioDto.getId(),
                        resolverNombre(destinatarioDto),
                        contactoPreferido
                ));

        /*
         * Aunque el destinatario ya existiera, actualizamos los datos
         * recibidos desde el servicio que originó el evento.
         */
        destinatario.setNombre(
                resolverNombre(destinatarioDto)
        );

        destinatario.setContactoPreferido(
                contactoPreferido
        );

        return destinatarioRepository.save(destinatario);
    }

    private TipoContacto resolverMedio(
            DestinatarioNotificacionDTO destinatarioDto
    ) {
        if (destinatarioDto.getMedioPreferido() != null
                && !destinatarioDto.getMedioPreferido().isBlank()) {

            return TipoContacto.valueOf(
                    destinatarioDto
                            .getMedioPreferido()
                            .trim()
                            .toUpperCase()
            );
        }

        if (destinatarioDto.getWhatsapp() != null
                && !destinatarioDto.getWhatsapp().isBlank()) {
            return TipoContacto.WHATSAPP;
        }

        if (destinatarioDto.getTelefono() != null
                && !destinatarioDto.getTelefono().isBlank()) {
            return TipoContacto.SMS;
        }

        if (destinatarioDto.getEmail() != null
                && !destinatarioDto.getEmail().isBlank()) {
            return TipoContacto.EMAIL;
        }

        throw new IllegalArgumentException(
                "El destinatario no tiene ningún contacto disponible"
        );
    }

    private String resolverContacto(
            DestinatarioNotificacionDTO destinatarioDto,
            TipoContacto medio
    ) {
        return switch (medio) {
            case EMAIL ->
                    validarContacto(
                            destinatarioDto.getEmail(),
                            "email"
                    );

            case SMS ->
                    validarContacto(
                            destinatarioDto.getTelefono(),
                            "teléfono"
                    );

            case WHATSAPP ->
                    validarContacto(
                            destinatarioDto.getWhatsapp(),
                            "WhatsApp"
                    );
        };
    }

    private String validarContacto(
            String contacto,
            String nombreCampo
    ) {
        if (contacto == null || contacto.isBlank()) {
            throw new IllegalArgumentException(
                    "El destinatario no tiene configurado el contacto para: "
                            + nombreCampo
            );
        }

        return contacto;
    }

    private String resolverNombre(
            DestinatarioNotificacionDTO destinatarioDto
    ) {
        if (destinatarioDto.getNombre() == null
                || destinatarioDto.getNombre().isBlank()) {
            return "Usuario";
        }

        return destinatarioDto.getNombre();
    }
}
