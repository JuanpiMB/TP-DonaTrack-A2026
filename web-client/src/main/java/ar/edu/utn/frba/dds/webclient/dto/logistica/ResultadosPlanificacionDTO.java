package ar.edu.utn.frba.dds.webclient.dto.logistica;

import lombok.Data;

@Data
public class ResultadosPlanificacionDTO {
  private int aplicadas;
  private int enCurso;
  private int conError;
  private int sinRuta;
}
