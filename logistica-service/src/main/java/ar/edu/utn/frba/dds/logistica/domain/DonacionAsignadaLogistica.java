package ar.edu.utn.frba.dds.logistica.domain;

import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import java.util.UUID;

public record DonacionAsignadaLogistica(
    UUID idDonacionResultante,
    String descripcionBien,
    Integer cantidad,
    Double pesoTotalKg,
    Double volumenTotalM3,
    UUID entidadId,
    String entidadRazonSocial,
    String direccionEntidad,
    Double latitudEntidad,
    Double longitudEntidad,
    DestinatarioNotificacionDTO entidadDestinatario,
    UUID donanteId,
    DestinatarioNotificacionDTO donanteDestinatario
) {
}
