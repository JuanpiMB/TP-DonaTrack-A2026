package ar.edu.utn.frba.dds.incentivos.responses;

import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import lombok.Getter;

@Getter
public class ProgresoMisionResponse {

  private String titulo;
  private String descripcion;
  private Double progresoActual;
  private int objetivoMision;
  private boolean completada;

  private ProgresoMisionResponse(String titulo, String descripcion, Double progresoActual, int objetivoMision, boolean completada) {

    this.titulo = titulo;
    this.descripcion = descripcion;
    this.progresoActual = progresoActual;
    this.objetivoMision = objetivoMision;
    this.completada = completada;

  }

  public static ProgresoMisionResponse from(ProgresoMision progresoMision) {
    return new ProgresoMisionResponse(
        progresoMision.getMision().getTitulo(),
        progresoMision.getMision().getDescripcion(),
        progresoMision.getProgresoActual(),
        progresoMision.getMision().getObjetivoMision(),
        progresoMision.estaCompletada()
    );
  }
}