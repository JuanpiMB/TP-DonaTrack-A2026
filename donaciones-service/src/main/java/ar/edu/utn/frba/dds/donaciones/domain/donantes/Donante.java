package ar.edu.utn.frba.dds.donaciones.domain.donantes;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Organizacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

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

    private String nombre;
    private String genero;
    private Date fechaDeNacimiento;
    private String direccion;
    private String DNI;
    private String razonSocial;

    @Enumerated(EnumType.STRING)
    private Organizacion tipoOrganizacion;

    private String rubro;
    private String usuarioBluesky;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "id_donante")
    private List<Representante> representantes = new ArrayList<>();

    private LocalDate ultimaDonacion;

    public Donante(String nombre, PerfilDeContacto contacto, Long id){
        this.tipo = TipoDonante.HUMANO;
        this.nombre = nombre;
        this.perfilDeContacto = contacto;
        this.ultimaDonacion = LocalDate.of(2018, 2, 28);
    }

    public Donante(String razonSocial, Organizacion organizacion, String rubro, Long id, PerfilDeContacto contacto, List<Representante> representantes){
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
