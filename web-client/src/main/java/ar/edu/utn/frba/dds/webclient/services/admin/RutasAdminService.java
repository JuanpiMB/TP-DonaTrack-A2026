package ar.edu.utn.frba.dds.webclient.services.admin;

import ar.edu.utn.frba.dds.webclient.dto.logistica.CamionDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.DonacionSinRutaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.PlanificacionEnviadaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.ResultadosPlanificacionDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.RutaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.admin.rutas.RutaVista;
import ar.edu.utn.frba.dds.webclient.services.api.LogisticaApiService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.ChoferDTO;
import ar.edu.utn.frba.dds.webclient.services.auth.AutenticacionApiService;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RutasAdminService {

  private static final String PLANIFICADA = "PLANIFICADA";

  private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  private static final Map<String, String> ESTADOS_TEXTO = Map.of(
      PLANIFICADA, "Planificada",
      "EN_CURSO", "En curso",
      "FINALIZADA", "Finalizada");

  private static final Map<String, String> ESTADOS_CSS = Map.of(
      PLANIFICADA, "badge_estado_lista",
      "EN_CURSO", "badge_estado_traslado",
      "FINALIZADA", "badge_estado_entregada");

  private final LogisticaApiService logisticaApiService;
  private final AutenticacionApiService autenticacionApiService;

  // Primero las que se pueden iniciar; dentro de cada grupo, la más reciente arriba
  public List<RutaVista> rutas() {
    Map<String, String> choferes = choferesPorCamion();
    Map<UUID, String> patentes = new HashMap<>();
    for (CamionDTO camion : logisticaApiService.obtenerCamiones()) {
      String chofer = choferes.get(camion.getIdCamion().toString());
      String etiqueta = chofer != null
              ? camion.getPatente() + " - Chofer: " + chofer
              : camion.getPatente();
      patentes.put(camion.getIdCamion(), camion.getPatente());
    }

    return logisticaApiService.obtenerRutas().stream()
        .sorted(Comparator
            .comparing((RutaDTO ruta) -> !PLANIFICADA.equals(ruta.getEstadoRuta()))
            .thenComparing(RutaDTO::getFecha, Comparator.nullsLast(Comparator.reverseOrder())))
        .map(ruta -> vista(ruta, patentes))
        .toList();
  }

  public PlanificacionEnviadaDTO planificar() {
    return logisticaApiService.planificarRutas();
  }

  public ResultadosPlanificacionDTO traerResultados() {
    return logisticaApiService.traerResultadosDePlanificacion();
  }

  // Si logística no responde, la página de rutas igual se muestra, sin el aviso
  public List<DonacionSinRutaDTO> donacionesSinRuta() {
    try {
      return logisticaApiService.obtenerDonacionesSinRuta();
    } catch (RuntimeException e) {
      return List.of();
    }
  }

  public void iniciar(UUID idRuta) {
    logisticaApiService.iniciarRuta(idRuta);
  }

  public List<CamionDTO> camionesDisponibles(){
    return logisticaApiService.obtenerCamiones().stream()
            .filter(camion -> Boolean.TRUE.equals(camion.getActivo()))
            .toList();
  }

  public void asignarCamion(UUID idRuta, UUID idCamion){
    logisticaApiService.asignarCamion(idRuta, idCamion);
  }


  private static RutaVista vista(RutaDTO ruta, Map<UUID, String> patentes) {
    LocalDate fecha = ruta.getFecha();
    String estado = ruta.getEstadoRuta();
    boolean planificada = PLANIFICADA.equals(estado);
    boolean tieneCamion = ruta.getIdCamion() != null;
    String nombreCamion = tieneCamion ? patentes.getOrDefault(ruta.getIdCamion(), "Camion sin datos") :
            "Sin camion asignado";

    return new RutaVista(
        ruta.getIdRuta(),
        fecha != null ? fecha.format(FORMATO_FECHA) : null,
        fecha != null ? fecha.toString() : null,
        ESTADOS_TEXTO.getOrDefault(String.valueOf(estado), String.valueOf(estado)),
        ESTADOS_CSS.get(String.valueOf(estado)),
        nombreCamion,
        tieneCamion,
        planificada,
        ruta.getDestinos() != null ? ruta.getDestinos() : List.of(),
        planificada && tieneCamion);
  }

  public Map<String, String> choferesPorCamion(){
    try {
        return autenticacionApiService.obtenerChoferes().stream()
                .filter(chofer -> chofer.getIdCamion() != null)
                .collect(Collectors.toMap(
                        chofer -> chofer.getIdCamion().toString(),
                        ChoferDTO::getNombre,
                        (uno, otro) -> uno
                ));
    }
    catch (RuntimeException e){
      return Map.of();
    }
  }
}
