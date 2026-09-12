package ar.edu.utn.frba.dds.notificaciones.domain.contactos;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;


@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
@Embeddable
public class Contacto {

    @Column(name = "contacto", nullable = false)
    @NonNull private String contacto;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_contacto", nullable = false)
    @NonNull private TipoContacto tipo;
}
