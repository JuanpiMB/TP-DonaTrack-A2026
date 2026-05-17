package ar.edu.utn.frba.dds.donaciones.models.entities.contactos;

import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
public class PerfilDeContacto {

  private List<MedioDeContacto> mediosDeContactos = new ArrayList<MedioDeContacto>();
  private MedioDeContacto contactoPredeterminado;

  //---------------------- CONSTRUCTOR ------------------------

  public PerfilDeContacto(MedioDeContacto contactoPredeterminado, List<MedioDeContacto> contactos) {
    this.contactoPredeterminado = contactoPredeterminado;
    this.mediosDeContactos = contactos;
  }

  //--------------------- GETTERS Y SETTERS -----------------------------

  public void setContactoPredeterminado (MedioDeContacto contacto) {
    this.contactoPredeterminado = contacto;
  }

  public List<MedioDeContacto> getMediosDeContacto(){
    return mediosDeContactos;
  }

  public MedioDeContacto getContactoPredeterminado(){
    if(this.mediosDeContactos.size() == 0 || this.contactoPredeterminado == null){
      // En este caso, el service deberia encargarse la lanzar una exception especifica, para mejorar
      // y mantenerlo simple, lanzo una exception en runtime.
      throw new RuntimeException("El metodo de contacto");
    }
    return this.contactoPredeterminado;
  }

  //----------------------------- METODOS ------------------------------

  public void agregarMediosDeContacto(MedioDeContacto[] mediosDeContacto){
    mediosDeContactos.addAll(List.of(mediosDeContacto));
  }

  public void eliminarMedioDeContacto(MedioDeContacto medioDeContacto){
    mediosDeContactos.remove(medioDeContacto);
  }

  public void sustituirMediosDeContacto(MedioDeContacto[] nuevosMediosDeContacto){
    mediosDeContactos = List.of(nuevosMediosDeContacto);
  }

}
