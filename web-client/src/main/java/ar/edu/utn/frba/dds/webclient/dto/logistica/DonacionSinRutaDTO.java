package ar.edu.utn.frba.dds.webclient.dto.logistica;

import java.util.UUID;
import lombok.Data;

// Donación asignada que logística todavía no pudo poner en una ruta, con el motivo
@Data
public class DonacionSinRutaDTO {
  private UUID idDonacion;
  private String descripcion;
  private Integer cantidad;
  private String entidad;
  private String direccion;
  private String motivo;
}
