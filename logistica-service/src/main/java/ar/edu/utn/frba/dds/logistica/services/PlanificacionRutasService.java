package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.logistica.domain.EntregaPlanificable;
import ar.edu.utn.frba.dds.logistica.domain.LotePlanificacion;
import ar.edu.utn.frba.dds.logistica.domain.Ruta;
import ar.edu.utn.frba.dds.logistica.domain.SolicitudPlanificacion;
import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.domain.entrega.HistorialEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoSolicitud;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.dds.logistica.repositories.SolicitudPlanificacionRepository;
import ar.edu.utn.frba.dds.logistica.requests.CallbackPlanificacionRequest;
import ar.edu.utn.frba.dds.logistica.services.ports.IntegracionDonaciones;
import ar.edu.utn.frba.dds.logistica.services.ports.PlanificadorDeRutasPort;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PlanificacionRutasService {

  private static final int TAMANIO_MAXIMO_LOTE = 100;

  private final IntegracionDonaciones integracionDonaciones;
  private final PlanificadorDeRutasPort planificadorPort;
  private final CamionRepository camionRepository;
  private final SolicitudPlanificacionRepository solicitudRepository;
  private final RutaRepository rutaRepository;
  private final EntregaRepository entregaRepository;

  public PlanificacionRutasService(IntegracionDonaciones integracionDonaciones,
                                   PlanificadorDeRutasPort planificadorPort,
                                   CamionRepository camionRepository,
                                   SolicitudPlanificacionRepository solicitudRepository,
                                   RutaRepository rutaRepository,
                                   EntregaRepository entregaRepository) {
    this.integracionDonaciones = integracionDonaciones;
    this.planificadorPort = planificadorPort;
    this.camionRepository = camionRepository;
    this.solicitudRepository = solicitudRepository;
    this.rutaRepository = rutaRepository;
    this.entregaRepository = entregaRepository;
  }

  public List<SolicitudPlanificacion> planificarJornadaSiguiente() {
    List<EntregaPlanificable> entregas = integracionDonaciones.obtenerAsignadas();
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
      SolicitudPlanificacion solicitud = new SolicitudPlanificacion(fechaJornada, lote);
      solicitudRepository.guardar(solicitud);

      String requestId = planificadorPort.solicitarPlanificacion(
          new LotePlanificacion(fechaJornada, lote, camionesDisponibles));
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
    return aplicarResultado(solicitud, callback);
  }

  private boolean aplicarResultado(SolicitudPlanificacion solicitud,
                                   CallbackPlanificacionRequest callback) {
    if (solicitud.getEstado() != EstadoSolicitud.ENVIADA) {
      return false;
    }

    if (callback.esFallo()) {
      solicitud.setEstado(EstadoSolicitud.FALLIDA);
      return true;
    }

    if (callback.data() != null) {
      for (CallbackPlanificacionRequest.Route route : callback.data().routes()) {
        registrarRuta(solicitud, route);
      }
    }

    solicitud.setEstado(callback.tieneNoAsignadas() ? EstadoSolicitud.PARCIAL : EstadoSolicitud.COMPLETADA);
    return true;
  }

  private void registrarRuta(SolicitudPlanificacion solicitud,
                             CallbackPlanificacionRequest.Route route) {
    Long idCamion = Long.parseLong(route.truckId());
    camionRepository.buscarCamionPorId(idCamion);

    List<CallbackPlanificacionRequest.Stop> stopsOrdenados = route.stops().stream()
        .sorted(Comparator.comparing(CallbackPlanificacionRequest.Stop::stopNumber))
        .toList();

    List<String> destinos = stopsOrdenados.stream()
        .map(stop -> buscarEntregaPlanificable(solicitud, Long.parseLong(stop.deliveryCode())))
        .filter(entregaPlanificable -> entregaPlanificable != null)
        .map(EntregaPlanificable::direccionDestino)
        .toList();

    Ruta ruta = new Ruta(siguienteIdRuta(), solicitud.getFechaJornada(), EstadoRuta.PLANIFICADA,
        null, destinos, idCamion);
    rutaRepository.guardarRuta(ruta);

    for (CallbackPlanificacionRequest.Stop stop : stopsOrdenados) {
      registrarEntrega(solicitud, stop, idCamion, ruta.getIdRuta());
    }
  }

  private void registrarEntrega(SolicitudPlanificacion solicitud,
                                CallbackPlanificacionRequest.Stop stop, Long idCamion, Long idRuta) {
    Long idDonacion = Long.parseLong(stop.deliveryCode());
    EntregaPlanificable entregaPlanificable = buscarEntregaPlanificable(solicitud, idDonacion);
    if (entregaPlanificable == null) {
      System.out.println("[PLANIFICACION RUTAS] Stop con deliveryCode desconocido: "
          + stop.deliveryCode());
      return;
    }

    List<HistorialEstadoEntrega> historial = new ArrayList<>();
    historial.add(new HistorialEstadoEntrega(EstadoEntrega.PENDIENTE, LocalDateTime.now()));

    Entrega entrega = new Entrega(siguienteIdEntrega(), EstadoEntrega.PENDIENTE,
        entregaPlanificable.direccionDestino(), null, null, null, stop.stopNumber(),
        List.of(idDonacion), idCamion, idRuta, entregaPlanificable.idEntidadBeneficiaria(), historial);
    entregaRepository.guardarEntrega(entrega);

    integracionDonaciones.marcarListaParaEntregar(idDonacion);
  }

  private EntregaPlanificable buscarEntregaPlanificable(SolicitudPlanificacion solicitud,
                                                         Long idDonacion) {
    return solicitud.getEntregas().stream()
        .filter(entregaPlanificable -> entregaPlanificable.idDonacion().equals(idDonacion))
        .findFirst()
        .orElse(null);
  }

  private Long siguienteIdRuta() {
    return rutaRepository.obtenerRutas().stream()
        .mapToLong(Ruta::getIdRuta)
        .max()
        .orElse(0L) + 1;
  }

  private Long siguienteIdEntrega() {
    return entregaRepository.obtenerEntregas().stream()
        .mapToLong(Entrega::getIdEntrega)
        .max()
        .orElse(0L) + 1;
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
