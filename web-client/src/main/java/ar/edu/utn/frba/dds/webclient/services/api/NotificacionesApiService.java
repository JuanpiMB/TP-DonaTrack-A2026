package ar.edu.utn.frba.dds.webclient.services.api;

import ar.edu.utn.frba.dds.webclient.dto.notificaciones.NotificacionDTO;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class NotificacionesApiService {

  private final WebApiCallerService webApiCallerService;
  private final String notificacionesServiceUrl;

  public NotificacionesApiService(
      WebApiCallerService webApiCallerService,
      @Value("${notificaciones.service.url}") String notificacionesServiceUrl) {
    this.webApiCallerService = webApiCallerService;
    this.notificacionesServiceUrl = notificacionesServiceUrl;
  }

  public List<NotificacionDTO> obtenerMisNotificaciones() {
    return webApiCallerService.getList(
        notificacionesServiceUrl + "/notificaciones/mias", NotificacionDTO.class);
  }
}
