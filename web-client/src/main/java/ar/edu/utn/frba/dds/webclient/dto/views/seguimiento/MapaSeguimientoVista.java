package ar.edu.utn.frba.dds.webclient.dto.views.seguimiento;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MapaSeguimientoVista {
  private List<String> entregas;
  private String consultadoA;
  private List<Lugar> destinos;
  private Lugar deposito;
  private List<Camion> camiones;

  @Data
  @AllArgsConstructor
  public static class Lugar {
    private String nombre;
    private String direccion;
    private Double latitud;
    private Double longitud;
  }

  @Data
  @AllArgsConstructor
  public static class Camion {
    private String idCamion;
    private String patente;
    private Double latitud;
    private Double longitud;
    private String actualizadoA;
    private List<String> bienes;
  }
}
