package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.donacion.DonacionAsignadaLogistica;
import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.domain.entrega.HistorialEstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoRuta;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoSolicitud;
import ar.edu.utn.frba.dds.logistica.domain.planificacion.EntregaPlanificable;
import ar.edu.utn.frba.dds.logistica.domain.planificacion.LotePlanificacion;
import ar.edu.utn.frba.dds.logistica.domain.planificacion.SolicitudPlanificacion;
import ar.edu.utn.frba.dds.logistica.domain.ruta.Ruta;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.repositories.DonacionAsignadaRepository;
import ar.edu.utn.frba.dds.logistica.repositories.EntregaRepository;
import ar.edu.utn.frba.dds.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.dds.logistica.repositories.SolicitudPlanificacionRepository;
import ar.edu.utn.frba.dds.logistica.requests.CallbackPlanificacionRequest;
import ar.edu.utn.frba.dds.logistica.responses.DonacionSinRutaResponse;
import ar.edu.utn.frba.dds.logistica.responses.ResultadosPlanificacionResponse;
import ar.edu.utn.frba.dds.logistica.services.ports.IntegracionDonaciones;
import ar.edu.utn.frba.dds.logistica.services.ports.PlanificacionNoEnviadaException;
import ar.edu.utn.frba.dds.logistica.services.ports.PlanificadorDeRutasPort;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.security.auth.callback.Callback;

@Service
public class PlanificacionRutasService {

  private final IntegracionDonaciones integracionDonaciones;
  private final PlanificadorDeRutasPort planificadorPort;
  private final CamionRepository camionRepository;
  private final SolicitudPlanificacionRepository solicitudRepository;
  private final RutaRepository rutaRepository;
  private final EntregaRepository entregaRepository;
  private final DonacionAsignadaRepository donacionAsignadaRepository;
  private final int tamanioMaximoLote;

  public PlanificacionRutasService(IntegracionDonaciones integracionDonaciones,
                                   PlanificadorDeRutasPort planificadorPort,
                                   CamionRepository camionRepository,
                                   SolicitudPlanificacionRepository solicitudRepository,
                                   RutaRepository rutaRepository,
                                   EntregaRepository entregaRepository,
                                   DonacionAsignadaRepository donacionAsignadaRepository,
                                   @Value("${planificacion.rutas.tamanio-maximo-lote}") int tamanioMaximoLote) {
    this.tamanioMaximoLote = tamanioMaximoLote;
    this.integracionDonaciones = integracionDonaciones;
    this.planificadorPort = planificadorPort;
    this.camionRepository = camionRepository;
    this.solicitudRepository = solicitudRepository;
    this.rutaRepository = rutaRepository;
    this.entregaRepository = entregaRepository;
    this.donacionAsignadaRepository = donacionAsignadaRepository;
  }

  public List<SolicitudPlanificacion> planificarJornadaSiguiente() {
    List<DonacionAsignadaLogistica> pendientes = donacionAsignadaRepository.buscarPendientes();

    // Una donación sin datos haría rechazar su lote entero todas las noches: se separa antes
    List<DonacionAsignadaLogistica> sinDatos = pendientes.stream()
        .filter(donacion -> !donacion.tieneDatosParaRutear())
        .toList();
    for (DonacionAsignadaLogistica donacion : sinDatos) {
      System.out.println("[PLANIFICACION RUTAS] La donación " + donacion.getIdDonacionResultante()
          + " no tiene ubicación/peso/volumen, queda pendiente.");
    }

    List<DonacionAsignadaLogistica> planificables = pendientes.stream()
        .filter(DonacionAsignadaLogistica::tieneDatosParaRutear)
        .toList();
    if (planificables.isEmpty()) {
      System.out.println("[PLANIFICACION RUTAS] No hay donaciones pendientes de planificar.");
      return List.of();
    }

    List<Camion> camionesDisponibles = camionRepository.obtenerCamiones().stream()
        .filter(Camion::estaDisponible)
        .toList();

    LocalDate fechaJornada = LocalDate.now().plusDays(1);
    List<SolicitudPlanificacion> solicitudes = new ArrayList<>();
    int lotesFallidos = 0;

    for (List<DonacionAsignadaLogistica> lote : particionarEnLotes(planificables, tamanioMaximoLote)) {
      try {
        solicitudes.add(enviarLote(lote, fechaJornada, camionesDisponibles));
      } catch (PlanificacionNoEnviadaException e) {
        // Un lote rechazado no frena al resto; sus donaciones siguen PENDIENTE
        lotesFallidos++;
        System.out.println("[PLANIFICACION RUTAS] No se pudo enviar un lote de " + lote.size()
            + " donaciones. tipo=" + e.getClass().getSimpleName());
      }
    }

    System.out.println("[PLANIFICACION RUTAS] Se enviaron " + solicitudes.size()
        + " lote(s), fallaron " + lotesFallidos + ", para " + planificables.size() + " donaciones.");
    return solicitudes;
  }

  private SolicitudPlanificacion enviarLote(List<DonacionAsignadaLogistica> lote,
                                            LocalDate fechaJornada,
                                            List<Camion> camionesDisponibles) {
    List<EntregaPlanificable> entregas = lote.stream()
        .map(EntregaPlanificable::desde)
        .toList();
    String requestId = planificadorPort.solicitarPlanificacion(
        new LotePlanificacion(fechaJornada, entregas, camionesDisponibles));

    // Recién con el lote aceptado por el planificador: si la llamada falla, siguen PENDIENTE
    for (DonacionAsignadaLogistica donacion : lote) {
      donacion.enviarAPlanificacion();
      donacionAsignadaRepository.guardar(donacion);
    }

    SolicitudPlanificacion solicitud = new SolicitudPlanificacion(fechaJornada, lote.stream()
        .map(DonacionAsignadaLogistica::getIdDonacionResultante)
        .toList());
    solicitud.setRequestId(requestId);
    solicitudRepository.guardar(solicitud);
    return solicitud;
  }

  public boolean procesarCallback(CallbackPlanificacionRequest callback) {
    SolicitudPlanificacion solicitud = solicitudRepository.buscarPorRequestId(callback.requestId());
    if (solicitud == null) {
      System.out.println("[PLANIFICACION RUTAS] Callback con requestId desconocido: "
          + callback.requestId());
      return false;
    }
    return aplicarResultado(solicitud, callback) >= 0;
  }

  // Alternativa al callback: le pregunta al planificador por los pedidos que siguen sin respuesta
  public ResultadosPlanificacionResponse traerResultadosPendientes() {
    int aplicadas = 0;
    int enCurso = 0;
    int conError = 0;
    int sinRuta = 0;

    for (SolicitudPlanificacion solicitud : solicitudRepository.buscarEnviadas()) {
      try {
        Optional<CallbackPlanificacionRequest> resultado =
            planificadorPort.consultarResultado(solicitud.getRequestId());
        int devueltas = resultado.isPresent() ? aplicarResultado(solicitud, resultado.get()) : -1;
        if (devueltas >= 0) {
          aplicadas++;
          sinRuta += devueltas;
        } else {
          enCurso++;
        }
      } catch (RuntimeException e) {
        conError++;
        System.out.println("[PLANIFICACION RUTAS] No se pudo traer el resultado de "
            + solicitud.getRequestId() + ". tipo=" + e.getClass().getSimpleName());
      }
    }
    return new ResultadosPlanificacionResponse(aplicadas, enCurso, conError, sinRuta);
  }

  // Las donaciones asignadas que siguen pendientes, con el motivo por el que todavía no tienen ruta
  public List<DonacionSinRutaResponse> donacionesSinRuta() {
    List<DonacionAsignadaLogistica> pendientes = donacionAsignadaRepository.buscarPendientes();
    if (pendientes.isEmpty()) {
      return List.of();
    }

    List<Camion> camionesActivos = camionRepository.obtenerCamiones().stream()
        .filter(Camion::estaDisponible)
        .toList();
    double maximoVolumen = camionesActivos.stream()
        .map(Camion::getCapacidadVolumenM3)
        .filter(valor -> valor != null)
        .mapToDouble(Double::doubleValue)
        .max().orElse(0);
    double maximoPeso = camionesActivos.stream()
        .map(Camion::getCapacidadCargaKG)
        .filter(valor -> valor != null)
        .mapToDouble(Double::doubleValue)
        .max().orElse(0);

    // De cada donación interesa el último pedido ya resuelto en el que viajó
    Map<UUID, SolicitudPlanificacion> ultimaResueltaPorDonacion = new HashMap<>();
    solicitudRepository.obtenerTodas().stream()
        .filter(solicitud -> solicitud.getEstado() != EstadoSolicitud.ENVIADA)
        .filter(solicitud -> solicitud.getIdsDonaciones() != null)
        .sorted(Comparator.comparing(SolicitudPlanificacion::getEnviadaEn,
            Comparator.nullsFirst(Comparator.naturalOrder())))
        .forEach(solicitud -> solicitud.getIdsDonaciones()
            .forEach(id -> ultimaResueltaPorDonacion.put(id, solicitud)));

    List<DonacionSinRutaResponse> sinRuta = new ArrayList<>();
    for (DonacionAsignadaLogistica donacion : pendientes) {
      String motivo = motivoSinRuta(donacion,
          ultimaResueltaPorDonacion.get(donacion.getIdDonacionResultante()),
          camionesActivos.isEmpty(), maximoVolumen, maximoPeso);
      if (motivo != null) {
        sinRuta.add(new DonacionSinRutaResponse(donacion.getIdDonacionResultante(),
            donacion.getDescripcionBien(), donacion.getCantidad(),
            donacion.getEntidadRazonSocial(), donacion.getDireccionEntidad(), motivo));
      }
    }
    return sinRuta;
  }

  // null = todavía no se intentó planificar y no hay nada que la frene: solo espera su turno
  private String motivoSinRuta(DonacionAsignadaLogistica donacion,
                               SolicitudPlanificacion ultimaResuelta,
                               boolean sinCamiones, double maximoVolumen, double maximoPeso) {
    if (!donacion.tieneDatosParaRutear()) {
      return "Le falta la ubicación de la entidad, el peso o el volumen, así que no se envía al "
          + "planificador.";
    }
    if (sinCamiones) {
      return "No hay camiones activos para planificar.";
    }
    if (donacion.getVolumenTotalM3() > maximoVolumen) {
      return String.format("Ocupa %.1f m³ y el camión activo más grande carga %.1f m³: no entra "
          + "en ningún camión.", donacion.getVolumenTotalM3(), maximoVolumen);
    }
    if (donacion.getPesoTotalKg() > maximoPeso) {
      return String.format("Pesa %.0f kg y el camión activo más grande carga %.0f kg: no entra "
          + "en ningún camión.", donacion.getPesoTotalKg(), maximoPeso);
    }
    if (ultimaResuelta == null) {
      return null;
    }
    String id = donacion.getIdDonacionResultante().toString();
    if (ultimaResuelta.getNoAsignadas() != null && ultimaResuelta.getNoAsignadas().containsKey(id)) {
      return "El planificador no la asignó a ningún camión: " + ultimaResuelta.getNoAsignadas().get(id);
    }
    if (ultimaResuelta.getEstado() == EstadoSolicitud.FALLIDA) {
      return "El planificador rechazó el pedido"
          + (ultimaResuelta.getMotivoFallo() != null ? ": " + ultimaResuelta.getMotivoFallo() : ".");
    }
    return "El planificador no la incluyó en ninguna ruta.";
  }

  // Devuelve cuántas donaciones del pedido quedaron sin ruta, o -1 si el pedido ya estaba resuelto
  private int aplicarResultado(SolicitudPlanificacion solicitud,
                               CallbackPlanificacionRequest callback) {
    if (solicitud.getEstado() != EstadoSolicitud.ENVIADA) {
      return -1;
    }

    Map<UUID, DonacionAsignadaLogistica> donacionesDelLote = new HashMap<>();
    for (DonacionAsignadaLogistica donacion
        : donacionAsignadaRepository.buscarPorIds(solicitud.getIdsDonaciones())) {
      donacionesDelLote.put(donacion.getIdDonacionResultante(), donacion);
    }

    if (callback.esFallo()) {
      String motivo = callback.error() != null
          ? callback.error().code() + " - " + callback.error().message()
          : null;
      System.out.println("[PLANIFICACION RUTAS] El planificador rechazó el pedido "
          + solicitud.getRequestId() + ". Motivo: " + motivo);
      solicitud.setMotivoFallo(motivo);
      solicitud.setEstado(EstadoSolicitud.FALLIDA);
      int devueltas = devolverAPendienteLasNoRuteadas(donacionesDelLote.values());
      solicitudRepository.guardar(solicitud);
      return devueltas;
    }

    if (callback.data() != null) {
      registrarNoAsignadas(solicitud, callback);
      for (CallbackPlanificacionRequest.Route route : callback.data().routes()) {
        registrarRuta(solicitud, route, donacionesDelLote);
      }
    }

    // Cubre las unassignedDeliveries y cualquier donación que el planificador haya omitido
    int devueltas = devolverAPendienteLasNoRuteadas(donacionesDelLote.values());

    solicitud.setEstado(callback.tieneNoAsignadas() ? EstadoSolicitud.PARCIAL : EstadoSolicitud.COMPLETADA);
    solicitudRepository.guardar(solicitud);
    return devueltas;
  }

  private void registrarRuta(SolicitudPlanificacion solicitud,
                             CallbackPlanificacionRequest.Route route,
                             Map<UUID, DonacionAsignadaLogistica> donacionesDelLote) {
    List<CallbackPlanificacionRequest.Stop> stopsOrdenados = route.stops()
            .stream().sorted(Comparator.comparing(CallbackPlanificacionRequest.Stop :: stopNumber))
            .toList();

    List<String> destinos = stopsOrdenados.stream()
            .map(stop -> donacionesDelLote.get(UUID.fromString(stop.deliveryCode())))
            .filter(donacion -> donacion != null)
            .map(DonacionAsignadaLogistica::getDireccionEntidad)
            .toList();

    Ruta ruta = rutaRepository.guardarRuta(
            new Ruta(null, solicitud.getFechaJornada(), EstadoRuta.PLANIFICADA, null, destinos, null)
    );

    for (CallbackPlanificacionRequest.Stop stop : stopsOrdenados) {
      registrarEntrega(stop, null, ruta.getIdRuta(), donacionesDelLote);
    }
  }

  private void registrarNoAsignadas(SolicitudPlanificacion solicitud,
                                    CallbackPlanificacionRequest callback){
    List <CallbackPlanificacionRequest.UnassignedDelivery> sinAsignar  = callback.data().unassignedDeliveries();

    if(sinAsignar == null || sinAsignar.isEmpty()){
      return;
    }

    Map<String, String> motivosPorDonacion = new HashMap<>();

    for (CallbackPlanificacionRequest.UnassignedDelivery noAsignada : sinAsignar) {
      motivosPorDonacion.put(noAsignada.deliveryCode(), noAsignada.reason());

      System.out.println("[PLANIFICACION RUTAS] Donación sin asignar: "
          + noAsignada.deliveryCode() + ". "
          + "Vuelve a pendiente, se replanifica en la próxima corrida.");
    }

    solicitud.setNoAsignadas(motivosPorDonacion);
  }

  private void registrarEntrega(CallbackPlanificacionRequest.Stop stop, UUID idCamion, UUID idRuta,
                                Map<UUID, DonacionAsignadaLogistica> donacionesDelLote) {
    UUID idDonacion = UUID.fromString(stop.deliveryCode());
    DonacionAsignadaLogistica donacion = donacionesDelLote.get(idDonacion);
    if (donacion == null) {
      System.out.println("[PLANIFICACION RUTAS] Stop con deliveryCode desconocido: "
          + stop.deliveryCode());
      return;
    }
    // Un stop repetido no genera una segunda entrega
    if (!donacion.estaEnPlanificacion()) {
      System.out.println("[PLANIFICACION RUTAS] Stop repetido para la donación " + idDonacion
          + " (estado " + donacion.getEstado() + "), se ignora.");
      return;
    }

    List<HistorialEstadoEntrega> historial = new ArrayList<>();
    historial.add(new HistorialEstadoEntrega(EstadoEntrega.PENDIENTE, LocalDateTime.now()));

    Entrega entrega = new Entrega(null, EstadoEntrega.PENDIENTE,
        donacion.getDireccionEntidad(), null, null, null, stop.stopNumber(),
        List.of(idDonacion), idCamion, idRuta, donacion.getEntidadId(), historial);
    entregaRepository.guardarEntrega(entrega);

    donacion.marcarRuteada();
    donacionAsignadaRepository.guardar(donacion);

    integracionDonaciones.marcarListaParaEntregar(idDonacion);
  }

  private int devolverAPendienteLasNoRuteadas(Collection<DonacionAsignadaLogistica> donaciones) {
    int devueltas = 0;
    for (DonacionAsignadaLogistica donacion : donaciones) {
      if (donacion.estaEnPlanificacion()) {
        donacion.volverAPendiente();
        donacionAsignadaRepository.guardar(donacion);
        devueltas++;
      }
    }
    return devueltas;
  }

  static <T> List<List<T>> particionarEnLotes(List<T> elementos, int tamanioMaximo) {
    List<List<T>> lotes = new ArrayList<>();
    for (int inicio = 0; inicio < elementos.size(); inicio += tamanioMaximo) {
      int fin = Math.min(inicio + tamanioMaximo, elementos.size());
      lotes.add(new ArrayList<>(elementos.subList(inicio, fin)));
    }
    return lotes;
  }
}
