package ar.edu.utn.frba.dds.donaciones.domain.donantes;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Organizacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;
import ar.edu.utn.frba.dds.donaciones.domain.usuarios.Usuario;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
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

    // Ya no se usa: las cuentas viven en autenticacion-service. Queda en los donantes
    // importados antes hasta que se les crea la cuenta nueva; ahí se borra (orphanRemoval)
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "id_usuario")
    @JsonIgnore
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

    @Column
    private LocalDate fechaAlta;

    // Fecha en que se le avisó que está inactivo. Se limpia cuando vuelve a donar,
    // así se le avisa una sola vez por período de inactividad.
    @Column
    private LocalDate inactividadNotificadaEl;

    public Donante(String nombre, String genero, Date fechaNacimiento, String direccion, PerfilDeContacto contacto){
        this.tipo = TipoDonante.HUMANO;
        this.nombre = nombre;
        this.genero = genero;
        this.fechaDeNacimiento = fechaNacimiento;
        this.direccion = direccion;
        this.perfilDeContacto = contacto;
        this.ultimaDonacion = null;
        this.fechaAlta = LocalDate.now();
    }

    public Donante(String razonSocial, Organizacion organizacion, String rubro, PerfilDeContacto contacto, List<Representante> representantes){
        this.tipo = TipoDonante.JURIDICO;
        this.razonSocial = razonSocial;
        this.tipoOrganizacion = organizacion;
        this.rubro = rubro;
        this.perfilDeContacto = contacto;
        this.representantes = representantes;
        this.fechaAlta = LocalDate.now();
    }

    //----------------------------- METODOS --------------------------------------------

    public void registrarDonacion(LocalDate fecha) {
        this.ultimaDonacion = fecha;
        this.inactividadNotificadaEl = null;
    }

    public boolean debeNotificarseInactividad(LocalDate hoy, int diasDeInactividad) {
        if (inactividadNotificadaEl != null) {
            return false;
        }

        // Si nunca donó, la inactividad se cuenta desde el alta
        LocalDate desde = ultimaDonacion != null ? ultimaDonacion : fechaAlta;
        if (desde == null) {
            return false;
        }

        return ChronoUnit.DAYS.between(desde, hoy) >= diasDeInactividad;
    }

    public void marcarInactividadNotificada(LocalDate hoy) {
        this.inactividadNotificadaEl = hoy;
    }

    public void actualizarDatosPersonales(String nombre, String genero, Date fechaDeNacimiento,
                                          String direccion) {
        this.nombre = nombre;
        this.genero = genero;
        this.fechaDeNacimiento = fechaDeNacimiento;
        this.direccion = direccion;
    }

    public void actualizarDatosDeOrganizacion(String razonSocial, Organizacion tipoOrganizacion,
                                              String rubro) {
        this.razonSocial = razonSocial;
        this.tipoOrganizacion = tipoOrganizacion;
        this.rubro = rubro;
    }

    public void actualizarContactos(String telefono, String whatsapp, TipoContacto predeterminado) {
        if (perfilDeContacto == null) {
            perfilDeContacto = new PerfilDeContacto();
        }
        perfilDeContacto.reemplazarContacto(TipoContacto.SMS, telefono);
        perfilDeContacto.reemplazarContacto(TipoContacto.WHATSAPP, whatsapp);
        perfilDeContacto.elegirPredeterminado(predeterminado);
    }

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
