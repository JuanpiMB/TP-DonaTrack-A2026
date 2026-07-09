package ar.edu.utn.frba.dds.logistica.domain;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoSolicitud;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SolicitudPlanificacion {

  private Long id;
  private String requestId;
  private LocalDate fechaJornada;
  private List<Long> idsDonaciones;
  private EstadoSolicitud estado;
  private LocalDateTime enviadaEn;

  public SolicitudPlanificacion(LocalDate fechaJornada, List<Long> idsDonaciones) {
    this.fechaJornada = fechaJornada;
    this.idsDonaciones = idsDonaciones;
    this.estado = EstadoSolicitud.ENVIADA;
    this.enviadaEn = LocalDateTime.now();
  }
}
