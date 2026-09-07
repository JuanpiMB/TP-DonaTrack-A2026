package ar.edu.utn.frba.dds.incentivos.responses;

import ar.edu.utn.frba.dds.incentivos.domain.insignias.InsigniaObtenida;
import java.time.LocalDateTime;

public record InsigniaObtenidaResponse(
    String insigniaId,
    String nombre,
    String descripcion,
    LocalDateTime fechaObtencion,
    boolean esVisible
) {

  public static InsigniaObtenidaResponse from(InsigniaObtenida insigniaObtenida) {
    return new InsigniaObtenidaResponse(
        insigniaObtenida.getInsignia().getId(),
        insigniaObtenida.getInsignia().getNombre(),
        insigniaObtenida.getInsignia().getDescripcion(),
        insigniaObtenida.getFechaObtencion(),
        insigniaObtenida.isEsVisible()
    );
  }
}
