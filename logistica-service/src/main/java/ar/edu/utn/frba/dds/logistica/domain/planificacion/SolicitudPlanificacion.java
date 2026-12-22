package ar.edu.utn.frba.dds.logistica.domain.planificacion;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoSolicitud;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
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

  // Lo busca cada callback del planificador
  @Indexed
  private String requestId;
  private LocalDate fechaJornada;

  // Solo referencias: los datos de cada donación viven en DonacionAsignadaLogistica
  private List<UUID> idsDonaciones;
  private EstadoSolicitud estado;
  private LocalDateTime enviadaEn;
  private Map<String, String> noAsignadas;
  // Lo que informó el planificador cuando rechazó el pedido completo
  private String motivoFallo;

  public SolicitudPlanificacion(LocalDate fechaJornada, List<UUID> idsDonaciones) {
    this.fechaJornada = fechaJornada;
    this.idsDonaciones = idsDonaciones;
    this.estado = EstadoSolicitud.ENVIADA;
    this.enviadaEn = LocalDateTime.now();
  }
}
