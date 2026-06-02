package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;

public record AsignacionResultado(Long donanteId, Destinatario destinatarioDonante, DonacionResultante donacion, String handleBluesky) {}