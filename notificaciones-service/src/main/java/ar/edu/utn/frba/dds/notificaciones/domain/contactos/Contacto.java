package ar.edu.utn.frba.dds.notificaciones.domain.contactos;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NonNull;

import java.util.UUID;

@Entity
//@Table(name = "contacto")
@Data
public class Contacto {
/*    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_contacto;*/

//  @Column
    @NonNull private String contacto;

//    @Enumerated(EnumType.STRING)
//    @Column
    @NonNull private TipoContacto tipo;
}
