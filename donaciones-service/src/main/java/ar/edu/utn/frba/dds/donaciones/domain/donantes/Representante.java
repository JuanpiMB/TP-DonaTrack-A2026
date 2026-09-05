package ar.edu.utn.frba.dds.donaciones.domain.donantes;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import jakarta.persistence.*;
import lombok.*;

import java.util.*;

@Setter
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "documento_representante",
            joinColumns = @JoinColumn(name = "id_representante")
    )
    private Set<Documento> documentos = new HashSet<>();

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

    public Representante(String nombre, String genero, Date fechaNacimiento, String direccion, Set<Documento> documentos, PerfilDeContacto medioContacto){
        this.nombre = nombre;
        this.genero = genero;
        this.fechaDeNacimiento = fechaNacimiento;
        this.direccion = direccion;
        this.documentos = documentos;
        this.medioContacto = medioContacto;
    }
}



