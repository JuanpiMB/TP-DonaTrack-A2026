package ar.edu.utn.frba.dds.donaciones.domain.contactos;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.UUID;

@Data
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA lo necesita
@AllArgsConstructor
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_contacto;

    @Column (nullable = false)
    private String contacto;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoContacto tipo;
}