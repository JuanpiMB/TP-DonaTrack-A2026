package ar.edu.utn.frba.dds.incentivos.models.entities;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Data
@AllArgsConstructor
public class EntradaRanking {
  private int posicion;
  private Donante donante;
  private int cantidadMisionesCumplidas;
  private boolean destacado;
}