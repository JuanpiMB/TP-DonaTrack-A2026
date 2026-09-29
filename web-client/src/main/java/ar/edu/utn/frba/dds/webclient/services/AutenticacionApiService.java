package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.TokensDTO;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AutenticacionApiService {

  private final WebApiCallerService webApiCallerService;
  private final String autenticacionServiceUrl;

  public AutenticacionApiService(
      WebApiCallerService webApiCallerService,
      @Value("${autenticacion.service.url}") String autenticacionServiceUrl) {
    this.webApiCallerService = webApiCallerService;
    this.autenticacionServiceUrl = autenticacionServiceUrl;
  }

  public TokensDTO ingresar(String correo, String clave) {
    return webApiCallerService.post(autenticacionServiceUrl + "/auth",
        Map.of("correo", correo, "clave", clave), TokensDTO.class);
  }
}
