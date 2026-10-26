package ar.edu.utn.frba.dds.donaciones.dto;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Documento;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;
import java.util.UUID;

public record DonanteResumenDTO(
    UUID id,
    TipoDonante tipo,
    String nombre,
    String razonSocial,
    Documento documento
) {
}
