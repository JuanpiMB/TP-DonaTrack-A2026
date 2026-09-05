package ar.edu.utn.frba.dds.notificaciones.domain.destinatarios;

import ar.edu.utn.frba.dds.notificaciones.domain.contactos.Contacto;
import jakarta.annotation.Nonnull;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;


@Entity
@Getter @Setter
@NoArgsConstructor
public class Destinatario {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_destinatario;

    @NonNull private String nombre;

    @Embedded
    @NonNull private Contacto contactoPreferido;

    public Destinatario(UUID id, @Nonnull String nombre, @Nonnull Contacto contacto) {
        this.id_destinatario = id;
        this.nombre = nombre;
        this.contactoPreferido = contacto;
    }
}
