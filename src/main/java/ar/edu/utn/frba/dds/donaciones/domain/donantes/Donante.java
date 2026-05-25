package ar.edu.utn.frba.dds.donaciones.domain.donantes;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Organizacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class Donante {

    private TipoDonante tipo;
    private PerfilDeContacto perfilDeContacto;
    private Long id;
    private String nombre;
    private String genero;
    private Date fechaDeNacimiento;
    private String direccion;
    private String DNI;
    private String razonSocial;
    private Organizacion tipoOrganizacion;
    private String rubro;
    private List<Representante> representantes;

    public Donante(String nombre, PerfilDeContacto contacto){
        this.tipo = TipoDonante.HUMANO;
        this.nombre = nombre;
        this.perfilDeContacto = contacto;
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
