package ar.edu.utn.frba.dds.incentivos.models.entities;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.NonNull;

@Data
public class InsigniaObtenida {

  @NonNull String donanteId;
  @NonNull private String donanteNombre;
  @NonNull private String handleBluesky;
  @NonNull private Insignia insignia;
  @NonNull private LocalDateTime fechaObtencion;

}
