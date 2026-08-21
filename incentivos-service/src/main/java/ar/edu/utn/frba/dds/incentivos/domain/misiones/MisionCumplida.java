package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mision_cumplida")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MisionCumplida {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID idMisionCumplida;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "mision_id", nullable = false)
  private Mision mision;

  @Column(name = "donante_id", nullable = false)
  private UUID donanteId;

  @Column(nullable = false)
  private LocalDateTime fechaCumplimiento;

  public MisionCumplida(Mision mision, UUID donanteId) {
    this.mision = mision;
    this.donanteId = donanteId;
    this.fechaCumplimiento = LocalDateTime.now();
  }
}