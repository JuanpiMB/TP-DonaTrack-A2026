package ar.edu.utn.frba.dds.webclient.dto.logistica;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class RutaChoferDTO {
  private UUID idRuta;
  private LocalDate fecha;
  private String estado;
  private String patente;
  private Lugar deposito;
  private List<Parada> paradas;

  @Data
  public static class Lugar {
    private String nombre;
    private Double latitud;
    private Double longitud;
  }

  @Data
  public static class Parada {
    private UUID idEntrega;
    private Integer orden;
    private String direccion;
    private String entidad;
    private String estado;
    private Double latitud;
    private Double longitud;
    private List<Bien> bienes;
  }

  @Data
  public static class Bien {
    private String descripcion;
    private Integer cantidad;
  }
}
