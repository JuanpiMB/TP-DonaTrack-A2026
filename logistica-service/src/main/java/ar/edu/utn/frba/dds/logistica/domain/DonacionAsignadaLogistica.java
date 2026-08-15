package ar.edu.utn.frba.dds.logistica.domain;

import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;

public record DonacionAsignadaLogistica(
    Long idDonacionResultante,
    String descripcionBien,
    Integer cantidad,
    Double pesoTotalKg,
    Double volumenTotalM3,
    Long entidadId,
    String entidadRazonSocial,
    String direccionEntidad,
    Double latitudEntidad,
    Double longitudEntidad,
    DestinatarioNotificacionDTO entidadDestinatario,
    Long donanteId,
    DestinatarioNotificacionDTO donanteDestinatario
) {
}
