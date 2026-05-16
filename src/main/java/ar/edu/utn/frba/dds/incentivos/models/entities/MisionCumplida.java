package ar.edu.utn.frba.dds.incentivos.models.entities;

public class MisionCumplida {

  private String donanteId;
  private String donanteNombre;
  private int cantidadMisiones;
  private String mes;

  public MisionCumplida(String donanteId, String donanteNombre, int cantidadMisiones, String mes) {
    this.donanteId = donanteId;
    this.donanteNombre = donanteNombre;
    this.cantidadMisiones = cantidadMisiones;
    this.mes = mes;
  }

  public String getDonanteId() { return donanteId; }
  public String getDonanteNombre() { return donanteNombre; }
  public int getCantidadMisiones() { return cantidadMisiones; }
  public String getMes() { return mes; }
}
