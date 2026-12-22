package ar.edu.utn.frba.dds.incentivos.responses;

import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;

public record ProgresoMisionResponse(
    String titulo,
    String descripcion,
    int objetivosActuales,
    int objetivoMision,
    int restante,
    Double progresoActual,
    boolean completada
) {

  public static ProgresoMisionResponse from(ProgresoMision progresoMision) {
    return new ProgresoMisionResponse(
        progresoMision.getMision().getTitulo(),
        progresoMision.getMision().getDescripcion(),
        progresoMision.getObjetivosActuales(),
        progresoMision.getMision().getObjetivoMision(),
        progresoMision.distanciaRestante(),
        progresoMision.porcentajeCompletado(),
        progresoMision.estaCompletada()
    );
  }
}
