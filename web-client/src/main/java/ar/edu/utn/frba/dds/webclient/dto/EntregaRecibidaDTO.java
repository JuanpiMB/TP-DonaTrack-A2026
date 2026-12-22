package ar.edu.utn.frba.dds.webclient.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class EntregaRecibidaDTO {
  private UUID idEntrega;
  private LocalDateTime fechaRecepcion;
  private Entidad entidad;
  private List<Bien> bienes;
  private List<String> fotos;
  private List<UUID> idsDonaciones;

  @Data
  public static class Entidad {
    private UUID idEntidad;
    private String razonSocial;
    private String direccion;
    private Double latitud;
    private Double longitud;
  }

  @Data
  public static class Bien {
    private String descripcion;
    private Integer cantidad;
    private Double pesoKg;
  }
}
