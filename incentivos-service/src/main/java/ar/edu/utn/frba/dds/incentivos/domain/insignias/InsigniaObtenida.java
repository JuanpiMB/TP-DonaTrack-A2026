package ar.edu.utn.frba.dds.incentivos.domain.insignias;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Data;

@Entity
@Table(name = "insignia_obtenida")
@Data
public class InsigniaObtenida {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "donante_id", nullable = false)
  private UUID donanteId;

  @Column(nullable = false)
  private String donanteNombre;

  private String handleBluesky;

  @ManyToOne
  @JoinColumn(name = "insignia_id", nullable = false)
  private Insignia insignia;

  @Column(nullable = false)
  private LocalDateTime fechaObtencion;

  @Column(nullable = false)
  private boolean esVisible;

  @Column(nullable = false)
  private boolean publicada;

  protected InsigniaObtenida() {
  }

  public InsigniaObtenida(
          UUID donanteId,
          String donanteNombre,
          String handleBluesky,
          Insignia insignia,
          boolean esVisible
  ) {
    this.donanteId = donanteId;
    this.donanteNombre = donanteNombre;
    this.handleBluesky = handleBluesky;
    this.insignia = insignia;
    this.fechaObtencion = LocalDateTime.now();
    this.esVisible = esVisible;
    this.publicada = false;
  }
}