package ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios;

import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.MedioDeNotificacion;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Destinatario {
    private String nombre;
    private String email;
    private String telefono;
    private MedioDeNotificacion medioPreferido;

}
