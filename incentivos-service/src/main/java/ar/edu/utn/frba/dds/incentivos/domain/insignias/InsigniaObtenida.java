package ar.edu.utn.frba.dds.incentivos.domain.insignias;

import ar.edu.utn.frba.dds.incentivos.domain.donantes.Donante;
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
  @Column(name = "id_insignia_obtenida")
  private UUID id;

  /*
   * Relación definida en el DCL:
   *
   * InsigniaObtenida -> Donante
   */
  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(
          name = "donante_id",
          nullable = false
  )
  private Donante donante;

  /*
   * Datos utilizados por el flujo de difusión
   * de insignias mediante n8n.
   *
   * Los mantenemos porque actualmente son necesarios
   * para generar la publicación.
   */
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
          Donante donante,
          String donanteNombre,
          String handleBluesky,
          Insignia insignia,
          boolean esVisible
  ) {

    if (donante == null) {
      throw new IllegalArgumentException(
              "El donante no puede ser null"
      );
    }

    if (insignia == null) {
      throw new IllegalArgumentException(
              "La insignia no puede ser null"
      );
    }

    this.donante = donante;
    this.donanteNombre = donanteNombre;
    this.handleBluesky = handleBluesky;
    this.insignia = insignia;
    this.fechaObtencion = LocalDateTime.now();
    this.esVisible = esVisible;
    this.publicada = false;
  }

  public void marcarComoPublicada() {
    this.publicada = true;
  }

  public void configurarVisibilidad(boolean esVisible) {
    this.esVisible = esVisible;
  }
}