package ar.edu.utn.frba.dds.notificaciones.dtos;

import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.TipoEventoNotificacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudNotificacionDTO {
    private String nombreDestinatario;
    private String emailDestinatario;
    private String telefonoDestinatario;
    private String mensaje;
    private String medio;
    private TipoEventoNotificacion tipoEvento;
}