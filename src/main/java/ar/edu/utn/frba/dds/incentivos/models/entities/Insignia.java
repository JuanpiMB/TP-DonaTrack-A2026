package ar.edu.utn.frba.dds.incentivos.models.entities;

import lombok.Getter;
import lombok.Setter;

@Getter
public class Insignia {

  private String id;
  private String nombre;
  private String descripcion;
  private String imagen;
  @Setter private Mision misionDondeSeObtuvo;

  public Insignia(String id, String nombre, String descripcion, String imagen) {
    this.id = id;
    this.nombre = nombre;
    this.descripcion = descripcion;
    this.imagen = imagen;
  }

}