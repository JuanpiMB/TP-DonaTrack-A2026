package ar.edu.utn.frba.dds.notificaciones.domain.destinatarios;

import ar.edu.utn.frba.dds.notificaciones.domain.contactos.Contacto;
import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "destinatario")
@Getter
@Setter
@NoArgsConstructor
public class Destinatario {

    @Id
    @Column(name = "id_destinatario", nullable = false)
    private UUID id_destinatario;

    @NonNull
    private String nombre;

    @Embedded
    @NonNull
    private Contacto contactoPreferido;

    public Destinatario(
            UUID id,
            @Nonnull String nombre,
            @Nonnull Contacto contacto
    ) {
        this.id_destinatario = id;
        this.nombre = nombre;
        this.contactoPreferido = contacto;
    }
}