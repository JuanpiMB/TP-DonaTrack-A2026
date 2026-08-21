package ar.edu.utn.frba.dds.donaciones.domain.contactos;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA lo necesita
@AllArgsConstructor
public class Contacto {

    @Column (nullable = false)
    private String contacto;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoContacto tipo;
}