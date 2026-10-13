package ar.edu.utn.frba.dds.webclient.services.api;

import ar.edu.utn.frba.dds.webclient.dto.logistica.CamionDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.ConfirmarEntregaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.EntregaActivaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.EntregaNoSatisfactoriaDTO;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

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

  public List<EntregaActivaDTO> obtenerEntregasActivas() {
    return webApiCallerService.getList(
        logisticaServiceUrl + "/entregas/activas", EntregaActivaDTO.class);
  }

  public void confirmarRecepcion(UUID idEntrega, List<String> fotos) {
    webApiCallerService.post(
        logisticaServiceUrl + "/entregas/" + idEntrega + "/confirmada",
        new ConfirmarEntregaDTO(fotos),
        Object.class);
  }

  public void marcarNoSatisfactoria(UUID idEntrega, String motivo, boolean replanificable) {
    webApiCallerService.post(
        logisticaServiceUrl + "/entregas/" + idEntrega + "/no-satisfactoria",
        new EntregaNoSatisfactoriaDTO(motivo, replanificable),
        Object.class);
  }
}
