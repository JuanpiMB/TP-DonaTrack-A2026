package ar.edu.utn.frba.dds.webclient.services.admin;

import ar.edu.utn.frba.dds.webclient.dto.logistica.CamionDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import ar.edu.utn.frba.dds.webclient.services.api.LogisticaApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CamionService {

  private final LogisticaApiService logisticaApiService;

  public List<CamionDTO> obtenerTodosLosCamiones() {
    return logisticaApiService.obtenerCamiones();
  }

  public CamionDTO crearCamion(CamionDTO camion) {
    validar(camion);
    return logisticaApiService.crearCamion(camion);
  }

  public CamionDTO actualizarCamion(UUID idCamion, CamionDTO camion) {
    validar(camion);
    return logisticaApiService.modificarCamion(idCamion, camion);
  }

  public CamionDTO darDeBaja(UUID idCamion) {
    CamionDTO camion = logisticaApiService.obtenerCamion(idCamion);
    camion.setActivo(false);
    return logisticaApiService.modificarCamion(idCamion, camion);
  }

  private void validar(CamionDTO camion) {
    Map<String, String> errores = new LinkedHashMap<>();

    if (camion.getPatente() == null || camion.getPatente().isBlank()) {
      errores.put("patente", "Ingresá la patente");
    }
    validarPositivo(errores, "alturaM", camion.getAlturaM(), "la altura");
    validarPositivo(errores, "capacidadVolumenM3", camion.getCapacidadVolumenM3(), "el volumen");
    validarPositivo(errores, "capacidadCargaKG", camion.getCapacidadCargaKG(), "la carga máxima");

    if (!errores.isEmpty()) {
      throw new ValidacionException(errores);
    }
  }

  private void validarPositivo(Map<String, String> errores, String campo, Double valor,
                               String nombre) {
    if (valor == null) {
      errores.put(campo, "Ingresá " + nombre);
    } else if (valor <= 0) {
      errores.put(campo, "Tiene que ser mayor a 0");
    }
  }
}
