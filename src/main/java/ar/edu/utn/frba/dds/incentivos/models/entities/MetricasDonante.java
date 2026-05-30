package ar.edu.utn.frba.dds.incentivos.models.entities;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MetricasDonante {

  private String donanteId;
  private int totalHistorico;
  private int totalPeriodoActual;
  private int organizacionesAyudadas;
  private int posicionRanking;
  private List<MetricaPorPeriodo> historicoPorPeriodo;

}