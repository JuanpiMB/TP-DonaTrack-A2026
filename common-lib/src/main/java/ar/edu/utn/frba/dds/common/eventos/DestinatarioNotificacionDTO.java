package ar.edu.utn.frba.dds.common.eventos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DestinatarioNotificacionDTO {

    private UUID id;

    private String nombre;

    private String email;

    private String telefono;

    private String whatsapp;

    private String medioPreferido;
}