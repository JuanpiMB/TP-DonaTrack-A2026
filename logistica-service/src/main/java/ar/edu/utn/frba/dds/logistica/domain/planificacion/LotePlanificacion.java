package ar.edu.utn.frba.dds.logistica.domain.planificacion;

import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import java.time.LocalDate;
import java.util.List;

public record LotePlanificacion(LocalDate fechaJornada, List<EntregaPlanificable> entregas, List<Camion> camiones) {
}
