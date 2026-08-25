package ar.edu.utn.frba.dds.notificaciones.domain.destinatarios;

import ar.edu.utn.frba.dds.notificaciones.domain.contactos.Contacto;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;


@Entity
@Table(name = "Destinatario")
@Getter @Setter
@NoArgsConstructor
@Data
public class Destinatario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_destinatario;

    @Column
    @NonNull private String nombre;

    @Embedded
    @AssociationOverride(
            name = "contacto",
            joinTable = @JoinTable(
                    name = "destinatario_contacto",
                    joinColumns = @JoinColumn(name = "id_destinatario")
            )
    )
    @NonNull private Contacto contactoPreferido;
}
