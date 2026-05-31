package ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios;

import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Destinatario {
    private String nombre;
    private String email;
    private String telefono;
    private String whatsapp;
    private MedioNotificacion medioPreferido;
}
