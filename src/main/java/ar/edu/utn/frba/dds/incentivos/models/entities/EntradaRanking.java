package ar.edu.utn.frba.dds.incentivos.models.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EntradaRanking {

  private int posicion;
  private String mes;
  private String donanteId;
  private String donanteNombre;
  private int cantidadMisiones;
  private boolean destacado;
}
