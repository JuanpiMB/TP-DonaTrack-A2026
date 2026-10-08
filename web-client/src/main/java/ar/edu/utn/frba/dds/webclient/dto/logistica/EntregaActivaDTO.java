package ar.edu.utn.frba.dds.webclient.dto.logistica;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class EntregaActivaDTO {
  private UUID idEntrega;
  private Integer orden;
  private List<Bien> bienes;
  private Destino destino;
  private Camion camion;
  private Posicion posicion;
  private List<Posicion> recorrido;
  private Origen origen;

  @Data
  public static class Bien {
    private String descripcion;
    private Integer cantidad;
  }

  @Data
  public static class Destino {
    private UUID idEntidad;
    private String razonSocial;
    private String direccion;
    private Double latitud;
    private Double longitud;
  }

  @Data
  public static class Camion {
    private UUID idCamion;
    private String patente;
  }

  @Data
  public static class Posicion {
    private Double latitud;
    private Double longitud;
    private LocalDateTime hora;
  }

  @Data
  public static class Origen {
    private String nombre;
    private Double latitud;
    private Double longitud;
  }
}
