package ar.edu.utn.frba.dds.notificaciones.eventos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DestinatarioNotificacionDTO {

    private String nombre;

    private String email;

    private String telefono;

    private String whatsapp;

    private String medioPreferido;
}