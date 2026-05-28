package ar.edu.utn.frba.dds.notificaciones.dtos;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionDTO {
    private Destinatario destinatario;
    private String medio;
    private String claveEvento;
    private Map<String, String> datosEvento;
}