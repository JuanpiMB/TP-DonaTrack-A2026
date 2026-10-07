package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.DonanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.DonanteNuevoDTO;
import ar.edu.utn.frba.dds.webclient.dto.EntidadDTO;
import ar.edu.utn.frba.dds.webclient.dto.EntidadNuevaDTO;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DonacionesApiService {

  private final WebApiCallerService webApiCallerService;
  private final String donacionesServiceUrl;

  public DonacionesApiService(WebApiCallerService webApiCallerService,
                              @Value("${donaciones.service.url}") String donacionesServiceUrl) {
    this.webApiCallerService = webApiCallerService;
    this.donacionesServiceUrl = donacionesServiceUrl;
  }

  public DonanteDTO crearDonante(DonanteNuevoDTO donante, String token) {
    return webApiCallerService.post(
        donacionesServiceUrl + "/donantes", donante, DonanteDTO.class, token);
  }

  public EntidadDTO crearEntidad(EntidadNuevaDTO entidad, String token) {
    return webApiCallerService.post(
        donacionesServiceUrl + "/entidades", entidad, EntidadDTO.class, token);
  }
}
