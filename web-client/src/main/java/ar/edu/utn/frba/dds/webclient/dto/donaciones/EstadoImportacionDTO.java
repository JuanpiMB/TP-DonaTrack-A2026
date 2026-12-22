package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class EstadoImportacionDTO {
  private UUID id;
  private String estado;
  private String nombreArchivo;
  private int totalFilas;
  private int procesados;
  private int creados;
  private int actualizados;
  private int porcentaje;
  private List<String> errores = List.of();
  private LocalDateTime inicio;
  private LocalDateTime fin;

  public boolean isEnCurso() {
    return "EN_CURSO".equals(estado);
  }

  public boolean isFallida() {
    return "FALLIDA".equals(estado);
  }
}
