package ar.edu.utn.frba.dds.incentivos.domain.insignias;

import lombok.Getter;

@Getter
public class Insignia {

  private String id;
  private String nombre;
  private String descripcion;

  public Insignia(String id, String nombre, String descripcion) {
    this.id = id;
    this.nombre = nombre;
    this.descripcion = descripcion;
  }

}