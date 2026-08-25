package ar.edu.utn.frba.dds.incentivos.domain.rankings;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EntradaRanking {

  @Column(nullable = false)
  private int posicion;

  @Column(name = "donante_id", nullable = false)
  private UUID donanteId;

  @Column(name = "donante_nombre", nullable = false)
  private String donanteNombre;

  @Column(name = "cantidad_misiones_cumplidas", nullable = false)
  private int cantidadMisionesCumplidas;

  @Column(nullable = false)
  private boolean destacado;
}