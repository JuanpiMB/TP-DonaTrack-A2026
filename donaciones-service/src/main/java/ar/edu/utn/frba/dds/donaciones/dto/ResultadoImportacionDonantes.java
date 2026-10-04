package ar.edu.utn.frba.dds.donaciones.dto;

import java.util.List;

public record ResultadoImportacionDonantes(
    int creados,
    int actualizados,
    List<String> errores
) {
}
