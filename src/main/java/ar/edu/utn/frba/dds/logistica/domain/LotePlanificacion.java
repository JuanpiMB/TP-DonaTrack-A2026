package ar.edu.utn.frba.dds.logistica.domain;

import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import java.util.List;

public record LotePlanificacion(List<EntregaPlanificable> entregas, List<Camion> camiones) {
}
