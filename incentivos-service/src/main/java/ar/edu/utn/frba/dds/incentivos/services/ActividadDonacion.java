package ar.edu.utn.frba.dds.incentivos.services;

import java.time.LocalDate;
import java.util.Set;

public record ActividadDonacion(LocalDate fecha, int totalBienes, Set<Long> entidadesAsignadas) {
}
