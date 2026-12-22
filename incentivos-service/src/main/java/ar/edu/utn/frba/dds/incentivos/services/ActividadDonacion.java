package ar.edu.utn.frba.dds.incentivos.services;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record ActividadDonacion(
        LocalDate fecha,
        int totalBienes,
        Set<UUID> entidadesAsignadas
) {
}