package ar.edu.utn.frba.dds.notificaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.notificaciones.factory.NotificacionFactory;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.registries.MedioNotificacionRegistry;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class NotificacionService {
    private final MedioNotificacionRegistry medioNotificacionRegistry;

    public NotificacionService(MedioNotificacionRegistry medioNotificacionRegistry) {
        this.medioNotificacionRegistry = medioNotificacionRegistry;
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
}