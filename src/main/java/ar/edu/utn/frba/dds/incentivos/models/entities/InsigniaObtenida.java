package ar.edu.utn.frba.dds.incentivos.models.entities;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class InsigniaObtenida {

  private String donanteId;
  private String donanteNombre;
  private String handleBluesky;
  private Insignia insignia;
  private LocalDateTime fechaObtencion;

  public InsigniaObtenida(String donanteId, String donanteNombre, String handleBluesky, Insignia insignia) {
    this.donanteId = donanteId;
    this.donanteNombre = donanteNombre;
    this.handleBluesky = handleBluesky;
    this.insignia = insignia;
    this.fechaObtencion = LocalDateTime.now();
  }
}
