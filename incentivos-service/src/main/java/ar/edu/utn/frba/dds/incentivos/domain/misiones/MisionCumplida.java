package ar.edu.utn.frba.dds.incentivos.domain.misiones;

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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "mision_cumplida",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_mision_cumplida_donante_mision",
                        columnNames = {
                                "donante_id",
                                "mision_id"
                        }
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MisionCumplida {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id_mision_cumplida")
  private UUID idMisionCumplida;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(
          name = "mision_id",
          nullable = false
  )
  private Mision mision;

  /*
   * Relación definida en el DCL:
   *
   * MisionCumplida -> Donante
   *
   * La tabla mision_cumplida tendrá la FK donante_id
   * apuntando a donante.id_donante.
   */
  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(
          name = "donante_id",
          nullable = false
  )
  private Donante donante;

  @Column(
          name = "fecha_cumplimiento",
          nullable = false
  )
  private LocalDateTime fechaCumplimiento;

  public MisionCumplida(
          Mision mision,
          Donante donante
  ) {

    if (mision == null) {
      throw new IllegalArgumentException(
              "La misión no puede ser null"
      );
    }

    if (donante == null) {
      throw new IllegalArgumentException(
              "El donante no puede ser null"
      );
    }

    this.mision = mision;
    this.donante = donante;
    this.fechaCumplimiento = LocalDateTime.now();
  }
}