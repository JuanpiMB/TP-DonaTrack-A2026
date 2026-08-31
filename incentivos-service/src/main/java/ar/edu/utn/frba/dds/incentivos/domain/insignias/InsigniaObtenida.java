package ar.edu.utn.frba.dds.incentivos.domain.insignias;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Data;

@Entity
@Table(
        name = "insignia_obtenida",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_insignia_obtenida_donante_insignia",
                        columnNames = {
                                "donante_id",
                                "insignia_id"
                        }
                )
        }
)
@Data
public class InsigniaObtenida {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(
          name = "donante_id",
          nullable = false
  )
  private UUID donanteId;

  @Column(
          name = "donante_nombre",
          nullable = false
  )
  private String donanteNombre;

  @Column(name = "handle_bluesky")
  private String handleBluesky;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(
          name = "insignia_id",
          nullable = false
  )
  private Insignia insignia;

  @Column(
          name = "fecha_obtencion",
          nullable = false
  )
  private LocalDateTime fechaObtencion;

  @Column(
          name = "es_visible",
          nullable = false
  )
  private boolean esVisible;

  @Column(
          name = "publicada",
          nullable = false
  )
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