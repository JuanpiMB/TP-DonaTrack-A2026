package ar.edu.utn.frba.dds.notificaciones.domain.destinatarios;

import ar.edu.utn.frba.dds.notificaciones.domain.contactos.Contacto;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;


//@Entity
@Getter @Setter
@NoArgsConstructor
public class Destinatario {

    private UUID id_destinatario;

    @NonNull private String nombre;

    @NonNull private Contacto contactoPreferido;
}
