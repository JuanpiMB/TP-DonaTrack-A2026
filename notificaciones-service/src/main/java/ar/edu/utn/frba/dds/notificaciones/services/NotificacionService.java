package ar.edu.utn.frba.dds.notificaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.notificaciones.domain.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.domain.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.factory.NotificacionFactory;
import ar.edu.utn.frba.dds.notificaciones.registries.MedioNotificacionRegistry;
import ar.edu.utn.frba.dds.notificaciones.repositories.NotificacionRepository;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class NotificacionService {

    private static final Set<String> FUERA_DE_LA_BANDEJA =
            Set.of("donante.credenciales", "clave.recuperacion", "clave.recuperacion.google");

    private final MedioNotificacionRegistry medioNotificacionRegistry;
    private final NotificacionRepository notificacionRepository;

    public NotificacionService(
            MedioNotificacionRegistry medioNotificacionRegistry,
            NotificacionRepository notificacionRepository
    ) {
        this.medioNotificacionRegistry = medioNotificacionRegistry;
        this.notificacionRepository = notificacionRepository;
    }

    public Notificacion procesarYEnviar(
            Destinatario destinatario,
            TipoContacto medioRequerido,
            String claveEvento,
            Map<String, String> datosEvento

    ) {
        TipoContacto medioAUsar =
                this.resolverMedio(destinatario, medioRequerido);

        String mensajeRenderizado =
                NotificacionFactory.crearMensaje(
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
            adaptador.notificar(
                    destinatario,
                    mensajeRenderizado
            );

            notificacion.marcarComoEnviada();

        } catch (Exception e) {

            System.err.println(
                    "Error enviando notificación por "
                            + medioAUsar
                            + ". tipo="
                            + e.getClass().getSimpleName()
            );

            notificacion.marcarComoFallida(e.getMessage());
        }

        return notificacionRepository.save(notificacion);
    }

    private TipoContacto resolverMedio(
            Destinatario destinatario,
            TipoContacto medioRequerido
    ) {
        if (medioRequerido != null) {
            return medioRequerido;
        }

        if (destinatario == null
                || destinatario.getContactoPreferido() == null) {

            throw new RuntimeException(
                    "No se indicó medio requerido y el destinatario no tiene medio preferido"
            );
        }

        return destinatario
                .getContactoPreferido()
                .getTipo();
    }

    public List<Notificacion> obtenerNotificacionesPorDestinatario(
            UUID idDestinatario
    ) {
        return notificacionRepository
                .findByDestinatarioId(idDestinatario)
                .stream()
                .filter(notificacion -> !FUERA_DE_LA_BANDEJA.contains(notificacion.getClaveEvento()))
                .toList();
    }
}
