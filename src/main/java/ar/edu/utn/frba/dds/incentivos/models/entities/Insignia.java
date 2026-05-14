package ar.edu.utn.frba.dds.incentivos.models.entities;

public class Insignia {

  private String id;
  private String nombre;
  private String descripcion;
  private boolean visible;

  public Insignia(String id, String nombre, String descripcion, boolean visible) {
    this.id = id;
    this.nombre = nombre;
    this.descripcion = descripcion;
    this.visible = visible;
  }

  public String getId() {
    return id;
  }

  public String getNombre() {
    return nombre;
  }

  public String getDescripcion() {
    return descripcion;
  }

  public boolean isVisible() {
    return visible;
  }
}
