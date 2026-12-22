package ar.edu.utn.frba.dds.logistica.services.ports;

import ar.edu.utn.frba.dds.logistica.domain.planificacion.LotePlanificacion;
import ar.edu.utn.frba.dds.logistica.requests.CallbackPlanificacionRequest;
import java.util.Optional;

public interface PlanificadorDeRutasPort {

  // Devuelve el requestId con el que va a llegar el callback.
  // Lanza PlanificacionNoEnviadaException si el pedido no fue aceptado.
  String solicitarPlanificacion(LotePlanificacion lote);

  // Mismo contenido que traería el callback. Vacío si el planificador todavía no terminó.
  Optional<CallbackPlanificacionRequest> consultarResultado(String requestId);
}
