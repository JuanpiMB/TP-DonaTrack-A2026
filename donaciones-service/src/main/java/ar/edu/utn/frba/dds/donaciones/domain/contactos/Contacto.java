package ar.edu.utn.frba.dds.donaciones.domain.contactos;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class Contacto {

    @Column (nullable = false)
    private String contacto;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoContacto tipo;
}