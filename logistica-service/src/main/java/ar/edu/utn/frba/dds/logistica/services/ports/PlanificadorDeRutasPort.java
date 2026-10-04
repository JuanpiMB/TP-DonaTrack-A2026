package ar.edu.utn.frba.dds.logistica.services.ports;

import ar.edu.utn.frba.dds.logistica.domain.planificacion.LotePlanificacion;

public interface PlanificadorDeRutasPort {

  // Devuelve el requestId con el que va a llegar el callback.
  // Lanza PlanificacionNoEnviadaException si el pedido no fue aceptado.
  String solicitarPlanificacion(LotePlanificacion lote);
}
