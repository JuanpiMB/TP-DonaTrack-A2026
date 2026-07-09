package ar.edu.utn.frba.dds.logistica.services.ports;

import ar.edu.utn.frba.dds.logistica.domain.LotePlanificacion;

public interface PlanificadorDeRutasPort {

  String solicitarPlanificacion(LotePlanificacion lote);
}
