package ar.edu.utn.frba.dds.webclient.services.admin;

import ar.edu.utn.frba.dds.webclient.dto.autenticacion.ChoferDTO;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.ChoferNuevoForm;
import ar.edu.utn.frba.dds.webclient.dto.autenticacion.CuentaCreadaDTO;
import ar.edu.utn.frba.dds.webclient.dto.logistica.CamionDTO;
import ar.edu.utn.frba.dds.webclient.exceptions.ValidacionException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import ar.edu.utn.frba.dds.webclient.services.api.LogisticaApiService;
import ar.edu.utn.frba.dds.webclient.services.auth.AutenticacionApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CamionService {

  private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

  private final LogisticaApiService logisticaApiService;
  private final AutenticacionApiService autenticacionApiService;

  // Clave = id del camión como texto, para leerlo directo desde la vista
  public Map<String, ChoferDTO> choferesPorCamion() {
    return autenticacionApiService.obtenerChoferes().stream()
        .filter(chofer -> chofer.getIdCamion() != null)
        .collect(Collectors.toMap(chofer -> chofer.getIdCamion().toString(), chofer -> chofer,
            (uno, otro) -> uno));
  }

  public CuentaCreadaDTO darDeAltaChofer(UUID idCamion, ChoferNuevoForm chofer) {
    Map<String, String> errores = new LinkedHashMap<>();
    if (chofer.getNombre() == null || chofer.getNombre().isBlank()) {
      errores.put("nombre", "Ingresá el nombre del chofer");
    }
    if (chofer.getCorreo() == null || !CORREO.matcher(chofer.getCorreo().trim()).matches()) {
      errores.put("correo", "Ingresá un correo válido, sin acentos ni ñ");
    }
    if (!errores.isEmpty()) {
      throw new ValidacionException(errores);
    }
    return autenticacionApiService.crearChofer(idCamion, chofer.getNombre().trim(), chofer.getCorreo().trim());
  }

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
