package ar.edu.utn.frba.dds.logistica.domain;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoSolicitud;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Index;
import dev.morphia.annotations.Indexed;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity("solicitud_planificacion")
public class SolicitudPlanificacion {
  @Id
  private UUID id;
  @Indexed
  private String requestId;
  private LocalDate fechaJornada;
  private List<EntregaPlanificable> entregas;
  private EstadoSolicitud estado;
  private LocalDateTime enviadaEn;
  private Map<String, String> noAsignadas;

  public SolicitudPlanificacion(LocalDate fechaJornada, List<EntregaPlanificable> entregas) {
    this.fechaJornada = fechaJornada;
    this.entregas = entregas;
    this.estado = EstadoSolicitud.ENVIADA;
    this.enviadaEn = LocalDateTime.now();
  }
}
