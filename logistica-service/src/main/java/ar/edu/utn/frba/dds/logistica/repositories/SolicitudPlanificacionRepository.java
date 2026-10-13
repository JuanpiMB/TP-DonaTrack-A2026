package ar.edu.utn.frba.dds.logistica.repositories;

import static dev.morphia.query.experimental.filters.Filters.eq;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoSolicitud;
import ar.edu.utn.frba.dds.logistica.domain.planificacion.SolicitudPlanificacion;
import dev.morphia.Datastore;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;

@Repository
public class SolicitudPlanificacionRepository {

  private final Datastore datastore;

  public SolicitudPlanificacionRepository(Datastore datastore) {
    this.datastore = datastore;
  }

  public SolicitudPlanificacion guardar(SolicitudPlanificacion solicitud) {
    if(solicitud.getId() == null){
      solicitud.setId(UUID.randomUUID());
    }
    return datastore.save(solicitud);
  }

  public List<SolicitudPlanificacion> obtenerTodas() {
    return datastore.find(SolicitudPlanificacion.class).iterator().toList();
  }

  public List<SolicitudPlanificacion> buscarEnviadas() {
    return datastore.find(SolicitudPlanificacion.class)
        .filter(eq("estado", EstadoSolicitud.ENVIADA))
        .iterator()
        .toList();
  }

  public SolicitudPlanificacion buscarPorRequestId(String requestId) {
    return datastore.find(SolicitudPlanificacion.class)
        .filter(eq("requestId", requestId))
        .first();
  }
}
