package ar.edu.utn.frba.dds.logistica.repositories;

import ar.edu.utn.frba.dds.logistica.domain.SolicitudPlanificacion;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class SolicitudPlanificacionRepository {

  private final List<SolicitudPlanificacion> solicitudes = new ArrayList<>();
  private final AtomicLong contador = new AtomicLong(1);

  public SolicitudPlanificacion guardar(SolicitudPlanificacion solicitud) {
    if (solicitud.getId() == null) {
      solicitud.setId(contador.getAndIncrement());
    }
    solicitudes.add(solicitud);
    return solicitud;
  }

  public List<SolicitudPlanificacion> obtenerTodas() {
    return solicitudes;
  }

  public SolicitudPlanificacion buscarPorRequestId(String requestId) {
    return solicitudes.stream()
        .filter(solicitud -> requestId.equals(solicitud.getRequestId()))
        .findFirst()
        .orElse(null);
  }
}
