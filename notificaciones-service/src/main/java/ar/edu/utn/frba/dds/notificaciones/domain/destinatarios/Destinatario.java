package ar.edu.utn.frba.dds.notificaciones.domain.destinatarios;

import ar.edu.utn.frba.dds.notificaciones.domain.contactos.Contacto;
import lombok.Data;
import lombok.NonNull;

@Data
public class Destinatario {
    @NonNull private String nombre;
    @NonNull private Contacto contactoPreferido;
}
