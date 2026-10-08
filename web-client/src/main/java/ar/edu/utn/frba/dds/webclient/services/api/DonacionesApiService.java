package ar.edu.utn.frba.dds.webclient.services.api;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.*;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

  public List<DonanteDTO> obtenerDonantes() {
    return webApiCallerService.getList(donacionesServiceUrl + "/donantes", DonanteDTO.class);
  }

  // Alta hecha por el administrador: donaciones le crea la cuenta y le manda la clave temporal
  public DonanteDTO registrarDonanteConCuenta(DonanteNuevoDTO donante) {
    return webApiCallerService.post(
        donacionesServiceUrl + "/administrador/donantes", donante, DonanteDTO.class);
  }

  public ResultadoImportacionDTO importarDonantes(MultipartFile archivo) {
    return webApiCallerService.postArchivo(
        donacionesServiceUrl + "/administrador/donantes/importar", "archivo", archivo,
        ResultadoImportacionDTO.class);
  }

  public int contarCuentasPendientes() {
    return webApiCallerService.get(urlCuentasPendientes(), CuentasPendientesDTO.class).getPendientes();
  }

  public ResultadoImportacionDTO crearCuentasPendientes() {
    return webApiCallerService.post(urlCuentasPendientes(), Map.of(), ResultadoImportacionDTO.class);
  }

  private String urlCuentasPendientes() {
    return donacionesServiceUrl + "/administrador/donantes/cuentas-pendientes";
  }

  public DonacionDTO crearDonacion(DonacionNuevaDTO donacion) {
    return webApiCallerService.post(
        donacionesServiceUrl + "/donaciones", donacion, DonacionDTO.class);
  }

  // Cada categoría trae sus subcategorías adentro
  public List<CategoriaDTO> obtenerCategorias() {
    return webApiCallerService.getList(donacionesServiceUrl + "/categorias", CategoriaDTO.class);
  }

  public EntidadDTO crearEntidad(EntidadNuevaDTO entidad, String token) {
    return webApiCallerService.post(
        donacionesServiceUrl + "/entidades", entidad, EntidadDTO.class, token);
  }

  public List<NecesidadDTO> obtenerNecesidades(UUID idEntidad) {
    return webApiCallerService.getList(urlNecesidades(idEntidad), NecesidadDTO.class);
  }

  public List<DonacionDTO> obtenerDonaciones() {
    return webApiCallerService.getList(
            donacionesServiceUrl + "/donaciones", DonacionDTO.class);
  }

  public List<PropuestaDTO> obtenerPropuestas() {
    return webApiCallerService.getList(
            donacionesServiceUrl + "/administrador" + "/propuestas", PropuestaDTO.class);
  }

  public List<EntidadDTO> obtenerEntidades() {
    return webApiCallerService.getList(
            donacionesServiceUrl + "/entidades" , EntidadDTO.class);
  }

  // El backend recibe los dos ids por query param, sin cuerpo
  public void asignarEntidad(UUID idPropuesta, UUID idEntidad) {
    webApiCallerService.post(
        donacionesServiceUrl + "/administrador/propuestas?idPropuesta=" + idPropuesta
            + "&idEntidad=" + idEntidad,
        Map.of(), Object.class);
  }

  public void cambiarEstado(UUID idResultante, CambioEstadoDTO cambio) {
    webApiCallerService.patch(
        donacionesServiceUrl + "/donaciones/resultantes/" + idResultante + "/estado",
        cambio, Object.class);
  }

  public NecesidadDTO crearNecesidad(UUID idEntidad, NecesidadDTO necesidad) {
    return webApiCallerService.post(urlNecesidades(idEntidad), necesidad, NecesidadDTO.class);
  }

  public NecesidadDTO modificarNecesidad(UUID idEntidad, UUID idNecesidad,
                                         NecesidadDTO necesidad) {
    return webApiCallerService.patch(
        urlNecesidades(idEntidad) + "/" + idNecesidad, necesidad, NecesidadDTO.class);
  }

  public void eliminarNecesidad(UUID idEntidad, UUID idNecesidad) {
    webApiCallerService.delete(urlNecesidades(idEntidad) + "/" + idNecesidad);
  }

  private String urlNecesidades(UUID idEntidad) {
    return donacionesServiceUrl + "/entidades/" + idEntidad + "/necesidades";
  }
}
