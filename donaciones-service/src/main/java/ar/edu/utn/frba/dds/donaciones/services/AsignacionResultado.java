package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;

public record AsignacionResultado(Long donanteId, DestinatarioNotificacionDTO destinatarioDonante, DonacionResultante donacion, String handleBluesky) {}
