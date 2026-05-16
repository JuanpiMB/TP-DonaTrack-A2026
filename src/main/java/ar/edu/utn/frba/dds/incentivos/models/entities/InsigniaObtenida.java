package ar.edu.utn.frba.dds.incentivos.models.entities;

import java.time.LocalDateTime;

public class InsigniaObtenida {

  private String donanteId;
  private String donanteNombre;
  private String handleBluesky;
  private Insignia insignia;
  private LocalDateTime fechaObtencion;

  public InsigniaObtenida(String donanteId, String donanteNombre, String handleBluesky, Insignia insignia) {
    this.donanteId = donanteId;
    this.donanteNombre = donanteNombre;
    this.insignia = insignia;
    this.handleBluesky = handleBluesky;
    this.fechaObtencion = LocalDateTime.now();
  }

  public String getDonanteId() { return donanteId; }
  public String getDonanteNombre() { return donanteNombre; }
  public String getHandleBluesky() { return handleBluesky; }
  public Insignia getInsignia() { return insignia; }
}
