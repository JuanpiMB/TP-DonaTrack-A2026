package ar.edu.utn.frba.dds.notificaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.notificaciones.factory.NotificacionFactory;
import ar.edu.utn.frba.dds.notificaciones.domain.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.domain.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.registries.MedioNotificacionRegistry;
import ar.edu.utn.frba.dds.notificaciones.repositories.NotificacionesRepository;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class NotificacionService {
    private final MedioNotificacionRegistry medioNotificacionRegistry;

    private final NotificacionesRepository notificacionesRepository;

    public NotificacionService(MedioNotificacionRegistry medioNotificacionRegistry, NotificacionesRepository notificacionesRepository) {
        this.medioNotificacionRegistry = medioNotificacionRegistry;
        this.notificacionesRepository = notificacionesRepository;
    }

    public Notificacion procesarYEnviar(
            Destinatario destinatario,
            TipoContacto medioRequerido,
            String claveEvento,
            Map<String, String> datosEvento
    ) {
        TipoContacto medioAUsar = this.resolverMedio(destinatario, medioRequerido);

        String mensajeRenderizado = NotificacionFactory.crearMensaje(
                claveEvento,
                destinatario,
                datosEvento
        );

        Notificacion notificacion = new Notificacion(
                destinatario,
                mensajeRenderizado,
                medioAUsar,
                claveEvento
        );

        MedioDeNotificacion adaptador =
                this.medioNotificacionRegistry.obtenerMedio(medioAUsar);

        try {
            adaptador.notificar(destinatario, mensajeRenderizado);
            notificacion.marcarComoEnviada();
        } catch (Exception e) {
            System.err.println(
                    "Error enviando notificación por "
                            + medioAUsar + ": " + e.getMessage()
            );
            notificacion.marcarComoFallida();
        }

        return notificacion;
    }

    private TipoContacto resolverMedio(Destinatario destinatario, TipoContacto medioRequerido) {
        if (medioRequerido != null) {
            return medioRequerido;
        }

        if (destinatario == null || destinatario.getContactoPreferido() == null) {
            throw new RuntimeException("No se indicó medio requerido y el destinatario no tiene medio preferido");
        }

        return destinatario.getContactoPreferido().getTipo();
    }

    public List<Notificacion> obtenerNotificacionesPorDestinatario(UUID idDestinatario) {
        return notificacionesRepository.findByDestinatario_Id((idDestinatario));
    }
}