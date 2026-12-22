package ar.edu.utn.frba.dds.common.eventos;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DonacionAsignadaEventoDTO {

  private UUID donacionId;

  private UUID donanteId;

  private DestinatarioNotificacionDTO destinatario;

  private String handleBluesky;

  private String categoriaNombre;

  private Integer cantidad;

  private String estado;

  private Long fechaEpochMillis;

  private UUID entidadId;
}