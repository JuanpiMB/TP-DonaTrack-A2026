package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.logistica.domain.EntregaPlanificable;
import ar.edu.utn.frba.dds.logistica.domain.LotePlanificacion;
import ar.edu.utn.frba.dds.logistica.domain.SolicitudPlanificacion;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoSolicitud;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.repositories.SolicitudPlanificacionRepository;
import ar.edu.utn.frba.dds.logistica.requests.CallbackPlanificacionRequest;
import ar.edu.utn.frba.dds.logistica.services.ports.DonacionesAsignadasPort;
import ar.edu.utn.frba.dds.logistica.services.ports.PlanificadorDeRutasPort;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PlanificacionRutasService {

  private static final int TAMANIO_MAXIMO_LOTE = 100;

  private final DonacionesAsignadasPort donacionesPort;
  private final PlanificadorDeRutasPort planificadorPort;
  private final CamionRepository camionRepository;
  private final SolicitudPlanificacionRepository solicitudRepository;

  public PlanificacionRutasService(DonacionesAsignadasPort donacionesPort,
                                   PlanificadorDeRutasPort planificadorPort,
                                   CamionRepository camionRepository,
                                   SolicitudPlanificacionRepository solicitudRepository) {
    this.donacionesPort = donacionesPort;
    this.planificadorPort = planificadorPort;
    this.camionRepository = camionRepository;
    this.solicitudRepository = solicitudRepository;
  }

  public List<SolicitudPlanificacion> planificarJornadaSiguiente() {
    List<EntregaPlanificable> entregas = donacionesPort.obtenerAsignadas();
    if (entregas.isEmpty()) {
      System.out.println("[PLANIFICACION RUTAS] No hay donaciones en Asignación Realizada para rutear.");
      return List.of();
    }

    List<Camion> camionesDisponibles = camionRepository.obtenerCamiones().stream()
        .filter(Camion::estaDisponible)
        .toList();

    LocalDate fechaJornada = LocalDate.now().plusDays(1);
    List<SolicitudPlanificacion> solicitudes = new ArrayList<>();

    for (List<EntregaPlanificable> lote : particionarEnLotes(entregas, TAMANIO_MAXIMO_LOTE)) {
      List<Long> idsDonaciones = lote.stream().map(EntregaPlanificable::idDonacion).toList();
      SolicitudPlanificacion solicitud = new SolicitudPlanificacion(fechaJornada, idsDonaciones);
      solicitudRepository.guardar(solicitud);

      String requestId = planificadorPort.solicitarPlanificacion(
          new LotePlanificacion(lote, camionesDisponibles));
      solicitud.setRequestId(requestId);
      solicitudes.add(solicitud);
    }

    System.out.println("[PLANIFICACION RUTAS] Se enviaron " + solicitudes.size()
        + " lote(s) para " + entregas.size() + " donaciones.");
    return solicitudes;
  }

  public boolean procesarCallback(CallbackPlanificacionRequest callback) {
    SolicitudPlanificacion solicitud = solicitudRepository.buscarPorRequestId(callback.requestId());
    if (solicitud == null) {
      System.out.println("[PLANIFICACION RUTAS] Callback con requestId desconocido: "
          + callback.requestId());
      return false;
    }
    return aplicarResultado(solicitud, callback.esFallo(), callback.tieneNoAsignadas());
  }

  private boolean aplicarResultado(SolicitudPlanificacion solicitud, boolean esFallo,
                                   boolean hayNoAsignadas) {
    if (solicitud.getEstado() != EstadoSolicitud.ENVIADA) {
      return false;
    }
    if (esFallo) {
      solicitud.setEstado(EstadoSolicitud.FALLIDA);
    } else {
      solicitud.setEstado(hayNoAsignadas ? EstadoSolicitud.PARCIAL : EstadoSolicitud.COMPLETADA);
    }
    return true;
  }

  static List<List<EntregaPlanificable>> particionarEnLotes(List<EntregaPlanificable> entregas,
                                                            int tamanioMaximo) {
    List<List<EntregaPlanificable>> lotes = new ArrayList<>();
    for (int inicio = 0; inicio < entregas.size(); inicio += tamanioMaximo) {
      int fin = Math.min(inicio + tamanioMaximo, entregas.size());
      lotes.add(new ArrayList<>(entregas.subList(inicio, fin)));
    }
    return lotes;
  }
}
