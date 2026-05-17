package ar.edu.utn.frba.dds.donaciones.models.entities.donantes;

import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.models.entities.contactos.PerfilDeContacto;
import lombok.Getter;

import java.util.List;

@Getter
public class Donante {

    private Long id;
    private DonanteHumano donanteHumano;
    private DonanteJuridico donanteJuridico;
    private PerfilDeContacto perfilDeContacto;

    //---------------------- CONSTRUCTOR ------------------------

    public Donante(PerfilDeContacto contacto, DonanteHumano donanteHumano, DonanteJuridico donanteJuridico){
        this.perfilDeContacto = contacto;
        this.donanteJuridico = donanteJuridico;
        this.donanteHumano = donanteHumano;
    }

    //------------------------------------- GETTERS Y SETTERS ---------------------------

    public PerfilDeContacto getPerfilContacto() {
        return perfilDeContacto;
    }

    public MedioDeContacto getMedioDeContactoPredeterminado(){
        return perfilDeContacto.getContactoPredeterminado();
    }

    public List<MedioDeContacto> getMediosDeContacto(){
        return perfilDeContacto.getMediosDeContacto();
    }

    //----------------------------- METODOS --------------------------------------------

    public void agregarMediosDeContacto(MedioDeContacto[] mediosDeContactos){
        perfilDeContacto.agregarMediosDeContacto(mediosDeContactos);
    }

    public void eliminarMedioDeContacto(MedioDeContacto medioDeContacto){
        perfilDeContacto.eliminarMedioDeContacto(medioDeContacto);
    }

    public void sustituirMediosDeContacto(MedioDeContacto[] nuevosMediosDeContacto){
        perfilDeContacto.sustituirMediosDeContacto(nuevosMediosDeContacto);
    }

    public void establecerMetodoPredeterminado(MedioDeContacto medioDeContacto){
        perfilDeContacto.setContactoPredeterminado(medioDeContacto);
    }
};
