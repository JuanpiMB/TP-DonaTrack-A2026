package ar.edu.utn.frba.dds.donaciones.domain.donantes;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Organizacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;
import ar.edu.utn.frba.dds.donaciones.domain.usuarios.Usuario;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name="donante")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Donante {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @Enumerated(EnumType.STRING)
    @Column(name="tipo_donante")
    private TipoDonante tipo;

    @Embedded
    @AssociationOverride(
            name = "contactos",
            joinTable = @JoinTable(
                    name = "donante_contacto",
                    joinColumns = @JoinColumn(name = "id_donante")
            )
    )
    private PerfilDeContacto perfilDeContacto;

    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column
    private String nombre;

    @Column
    private String genero;

    @Column
    private Date fechaDeNacimiento;

    @Column
    private String direccion;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "documento_donante",
            joinColumns = @JoinColumn(name = "id_donante")
    )
    private Set<Documento> documentos = new HashSet<>();

    @Column
    private String razonSocial;

    @Enumerated(EnumType.STRING)
    private Organizacion tipoOrganizacion;

    @Column
    private String rubro;

    @Column
    private String usuarioBluesky;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "id_donante")
    private List<Representante> representantes = new ArrayList<>();

    @Column
    private LocalDate ultimaDonacion;

    public Donante(String nombre, String genero, Date fechaNacimiento, String direccion, PerfilDeContacto contacto){
        this.tipo = TipoDonante.HUMANO;
        this.nombre = nombre;
        this.genero = genero;
        this.fechaDeNacimiento = fechaNacimiento;
        this.direccion = direccion;
        this.perfilDeContacto = contacto;
        this.ultimaDonacion = null;
    }

    public Donante(String razonSocial, Organizacion organizacion, String rubro, PerfilDeContacto contacto, List<Representante> representantes){
        this.tipo = TipoDonante.JURIDICO;
        this.razonSocial = razonSocial;
        this.tipoOrganizacion = organizacion;
        this.rubro = rubro;
        this.perfilDeContacto = contacto;
        this.representantes = representantes;
    }

    //----------------------------- METODOS --------------------------------------------

    public void agregarContacto(Contacto contacto){
        perfilDeContacto.agregarContacto(contacto);
    }

    public void establecerMetodoPredeterminado(Contacto contacto){
        perfilDeContacto.setContactoPredeterminado(contacto);
    }

    public void agregarRepresante(Representante representante){
        if(this.tipo == TipoDonante.JURIDICO) {
            representantes.add(representante);
        }
    }

    public void eliminarRepresante(Representante representante){
        if(this.tipo == TipoDonante.JURIDICO) {
            representantes.remove(representante);
        }
    }

};
