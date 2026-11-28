package ar.edu.utn.frba.dds.webclient.services.api;

import ar.edu.utn.frba.dds.webclient.dto.logistica.RutaChoferDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.CamionDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.DonacionSinRutaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.EntregaActivaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.EntregaNoSatisfactoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.PlanificacionEnviadaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.ResultadosPlanificacionDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.RutaDTO;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class LogisticaApiService {

  private final WebApiCallerService webApiCallerService;
  private final String logisticaServiceUrl;

  public LogisticaApiService(WebApiCallerService webApiCallerService,
                             @Value("${logistica.service.url}") String logisticaServiceUrl) {
    this.webApiCallerService = webApiCallerService;
    this.logisticaServiceUrl = logisticaServiceUrl;
  }

  public List<CamionDTO> obtenerCamiones() {
    return webApiCallerService.getList(logisticaServiceUrl + "/camiones", CamionDTO.class);
  }

  public CamionDTO obtenerCamion(UUID idCamion) {
    return webApiCallerService.get(logisticaServiceUrl + "/camiones/" + idCamion, CamionDTO.class);
  }

  public CamionDTO crearCamion(CamionDTO camion) {
    return webApiCallerService.post(logisticaServiceUrl + "/camiones", camion, CamionDTO.class);
  }

  public CamionDTO modificarCamion(UUID idCamion, CamionDTO camion) {
    return webApiCallerService.put(
        logisticaServiceUrl + "/camiones/" + idCamion, camion, CamionDTO.class);
  }

  public List<RutaDTO> obtenerRutas() {
    return webApiCallerService.getList(logisticaServiceUrl + "/rutas", RutaDTO.class);
  }

  public List<RutaChoferDTO> obtenerMisRutas() {
    return webApiCallerService.getList(logisticaServiceUrl + "/rutas/mias", RutaChoferDTO.class);
  }

  public void enviarPosicion(UUID idRuta, double latitud, double longitud, double velocidadKmh,
                             LocalDateTime hora) {
    webApiCallerService.post(logisticaServiceUrl + "/rutas/" + idRuta + "/posicion",
        Map.of("latitud", latitud, "longitud", longitud, "velocidadKmh", velocidadKmh,
            "timestamp", hora.toString()),
        Object.class);
  }

  public void iniciarRuta(UUID idRuta) {
    webApiCallerService.post(
        logisticaServiceUrl + "/rutas/" + idRuta + "/iniciar", Map.of(), Object.class);
  }

  public PlanificacionEnviadaDTO planificarRutas() {
    return webApiCallerService.post(
        logisticaServiceUrl + "/rutas/planificacion", Map.of(), PlanificacionEnviadaDTO.class);
  }

  public ResultadosPlanificacionDTO traerResultadosDePlanificacion() {
    return webApiCallerService.post(logisticaServiceUrl + "/rutas/planificacion/resultados",
        Map.of(), ResultadosPlanificacionDTO.class);
  }

  public List<DonacionSinRutaDTO> obtenerDonacionesSinRuta() {
    return webApiCallerService.getList(
        logisticaServiceUrl + "/rutas/planificacion/sin-ruta", DonacionSinRutaDTO.class);
  }

  public List<EntregaActivaDTO> obtenerEntregasActivas() {
    return webApiCallerService.getList(
        logisticaServiceUrl + "/entregas/activas", EntregaActivaDTO.class);
  }

  public void confirmarRecepcion(UUID idEntrega, List<MultipartFile> fotos) {
    webApiCallerService.postArchivos(
        logisticaServiceUrl + "/entregas/" + idEntrega + "/confirmada",
        "fotos",
        fotos,
        Object.class);
  }

  public void marcarNoSatisfactoria(UUID idEntrega, String motivo, boolean replanificable) {
    webApiCallerService.post(
        logisticaServiceUrl + "/entregas/" + idEntrega + "/no-satisfactoria",
        new EntregaNoSatisfactoriaDTO(motivo, replanificable),
        Object.class);
  }

  public void asignarCamion(UUID idRuta, UUID idCamion) {
    webApiCallerService.post(
            logisticaServiceUrl + "/rutas/" + idRuta + "/asignar-camion",
            Map.of("idCamion", idCamion),
            Object.class);
  }
}
