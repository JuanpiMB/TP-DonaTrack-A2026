package ar.edu.utn.frba.dds.notificaciones.controllers;

import ar.edu.utn.frba.dds.notificaciones.dtos.NotificacionDTO;
import ar.edu.utn.frba.dds.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/notificaciones")
public class NotificacionController {
    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> enviarNotificacion(
            @RequestBody NotificacionDTO solicitud
    ) {
        Notificacion notificacion = this.notificacionService.enviarSolicitud(solicitud);

        Map<String, Object> respuesta = Map.of(
                "destinatario", notificacion.getDestinatario().getNombre(),
                "mensaje", notificacion.getMensaje(),
                "medio", solicitud.getMedio(),
                "claveEvento", notificacion.getClaveEvento(),
                "estado", notificacion.getEstado().toString(),
                "fechaCreacion", notificacion.getFechaCreacion().toString(),
                "fechaEnvio", notificacion.getFechaEnvio() != null
                        ? notificacion.getFechaEnvio().toString()
                        : ""
        );

        return ResponseEntity.ok(respuesta);
    }
}