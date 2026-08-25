package ar.edu.utn.frba.dds.donaciones.domain.donantes;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Entity
@Table(name="representante")
public class Representante {
    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    private UUID id_representante;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String genero;

    @Column(nullable = false)
    private Date fechaDeNacimiento;

    @Column(nullable = false)
    private String DNI;

    @Column(nullable = false)
    private String direccion;

    @Embedded
    @AssociationOverride(
            name = "contactos",
            joinTable = @JoinTable(
                    name = "representante_contacto",
                    joinColumns = @JoinColumn(name = "id_representante")
            )
    )
    private PerfilDeContacto medioContacto;
}



