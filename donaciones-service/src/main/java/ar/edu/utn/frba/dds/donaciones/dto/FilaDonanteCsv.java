package ar.edu.utn.frba.dds.donaciones.dto;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDocumento;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;

public record FilaDonanteCsv(
    TipoDonante tipoPersona,
    TipoDocumento tipoDocumento,
    String numeroDocumento,
    String nombreORazonSocial,
    String email,
    String telefono
) {
}
