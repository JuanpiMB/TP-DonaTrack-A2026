package ar.edu.utn.frba.dds.incentivos.responses;

import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import java.time.LocalDateTime;
import java.util.UUID;

public record MisionCumplidaResponse(
    UUID misionId,
    String titulo,
    String descripcion,
    LocalDateTime fechaCumplimiento
) {

  public static MisionCumplidaResponse from(MisionCumplida misionCumplida) {
    return new MisionCumplidaResponse(
        misionCumplida.getMision().getIdMision(),
        misionCumplida.getMision().getTitulo(),
        misionCumplida.getMision().getDescripcion(),
        misionCumplida.getFechaCumplimiento()
    );
  }
}
