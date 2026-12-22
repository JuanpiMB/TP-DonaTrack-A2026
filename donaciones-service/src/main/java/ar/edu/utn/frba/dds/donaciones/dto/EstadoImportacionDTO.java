package ar.edu.utn.frba.dds.donaciones.dto;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoImportacion;
import ar.edu.utn.frba.dds.donaciones.domain.importacion.ImportacionDonantes;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record EstadoImportacionDTO(
    UUID id,
    EstadoImportacion estado,
    String nombreArchivo,
    int totalFilas,
    int procesados,
    int creados,
    int actualizados,
    int porcentaje,
    List<String> errores,
    LocalDateTime inicio,
    LocalDateTime fin
) {

  public static EstadoImportacionDTO de(ImportacionDonantes importacion) {
    int total = importacion.getTotalFilas();
    int procesados = importacion.getTotalProcesados();
    int porcentaje = total == 0
        ? (importacion.getEstado() == EstadoImportacion.EN_CURSO ? 0 : 100)
        : procesados * 100 / total;

    return new EstadoImportacionDTO(
        importacion.getId(),
        importacion.getEstado(),
        importacion.getNombreArchivo(),
        total,
        procesados,
        importacion.getTotalCreados(),
        importacion.getTotalActualizados(),
        porcentaje,
        List.copyOf(importacion.getErrores()),
        importacion.getInicio(),
        importacion.getFin());
  }
}
