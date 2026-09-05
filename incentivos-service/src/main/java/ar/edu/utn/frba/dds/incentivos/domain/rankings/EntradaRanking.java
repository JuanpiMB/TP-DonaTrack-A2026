package ar.edu.utn.frba.dds.incentivos.domain.rankings;

import ar.edu.utn.frba.dds.incentivos.domain.donantes.Donante;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EntradaRanking {

  @Column(
          name = "posicion",
          nullable = false
  )
  private int posicion;

  /*
   * Relación definida directamente en el DCL:
   *
   * EntradaRanking -> Donante
   */
  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(
          name = "donante_id",
          nullable = false
  )
  private Donante donante;

  @Column(
          name = "cantidad_misiones_cumplidas",
          nullable = false
  )
  private int cantidadMisionesCumplidas;

  @Column(
          name = "destacado",
          nullable = false
  )
  private boolean destacado;

  public EntradaRanking(
          int posicion,
          Donante donante,
          int cantidadMisionesCumplidas,
          boolean destacado
  ) {

    if (donante == null) {
      throw new IllegalArgumentException(
              "El donante no puede ser null"
      );
    }

    if (posicion <= 0) {
      throw new IllegalArgumentException(
              "La posición debe ser mayor a cero"
      );
    }

    if (cantidadMisionesCumplidas < 0) {
      throw new IllegalArgumentException(
              "La cantidad de misiones cumplidas no puede ser negativa"
      );
    }

    this.posicion = posicion;
    this.donante = donante;
    this.cantidadMisionesCumplidas =
            cantidadMisionesCumplidas;
    this.destacado = destacado;
  }
}