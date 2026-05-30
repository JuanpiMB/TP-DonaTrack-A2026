package ar.edu.utn.frba.dds.incentivos.models.entities;

import ar.edu.utn.frba.dds.donaciones.models.entities.donantes.Donante;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EntradaRanking {

  private int posicion;
  private Donante donante;
  private int cantidadMisionesCumplidas;
  private boolean destacado;
}