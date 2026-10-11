
package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.*;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DonacionesApiService {

  private final WebApiCallerService webApiCallerService;
  private final String donacionesServiceUrl;

  public DonacionesApiService(
          WebApiCallerService webApiCallerService,
          @Value("${donaciones.service.url}") String donacionesServiceUrl) {

    this.webApiCallerService = webApiCallerService;
    this.donacionesServiceUrl = donacionesServiceUrl;
  }

  public DonanteDTO crearDonante(DonanteNuevoDTO donante, String token) {
    return webApiCallerService.post(
            donacionesServiceUrl + "/donantes",
            donante,
            DonanteDTO.class,
            token);
  }

  public DonantePerfilDTO obtenerDonante(UUID idDonante){
    return webApiCallerService.get(
        donacionesServiceUrl + "/donantes/" + idDonante, DonantePerfilDTO.class
    );
  }

  public EntidadDTO crearEntidad(EntidadNuevaDTO entidad, String token) {
    return webApiCallerService.post(
            donacionesServiceUrl + "/entidades",
            entidad,
            EntidadDTO.class,
            token);
  }

  public List<NecesidadDTO> obtenerNecesidades(UUID idEntidad) {
    return webApiCallerService.getList(
            urlNecesidades(idEntidad),
            NecesidadDTO.class);
  }

  // CATEGORÍAS Y SUBCATEGORÍAS PARA ENTIDADES
  public List<CategoriaDTO> obtenerCategorias() {
    return webApiCallerService.getList(
            donacionesServiceUrl + "/categorias",
            CategoriaDTO.class);
  }

  public List<DonacionDTO> obtenerDonaciones() {
    return webApiCallerService.getList(
            donacionesServiceUrl + "/donaciones",
            DonacionDTO.class);
  }

  // Obtener las donaciones asignadas a la entidad autenticada.
  public List<DonacionAsignadaDTO> obtenerMisDonacionesAsignadas() {
    return webApiCallerService.getList(
            donacionesServiceUrl + "/donaciones/mis-asignadas",
            DonacionAsignadaDTO.class
    );
  }


  public List<PropuestaDTO> obtenerPropuestas() {
    return webApiCallerService.getList(
            donacionesServiceUrl + "/administrador" + "/propuestas",
            PropuestaDTO.class);
  }

  public List<EntidadDTO> obtenerEntidades() {
    return webApiCallerService.getList(
            donacionesServiceUrl + "/entidades",
            EntidadDTO.class);
  }

  // El backend recibe los dos ids por query param, sin cuerpo
  public void asignarEntidad(UUID idPropuesta, UUID idEntidad) {
    webApiCallerService.post(
            donacionesServiceUrl + "/administrador/propuestas?idPropuesta="
                    + idPropuesta
                    + "&idEntidad="
                    + idEntidad,
            Map.of(),
            Object.class);
  }

  public void cambiarEstado(UUID idResultante, CambioEstadoDTO cambio) {
    webApiCallerService.patch(
            donacionesServiceUrl + "/donaciones/resultantes/"
                    + idResultante
                    + "/estado",
            cambio,
            Object.class);
  }

  public NecesidadDTO crearNecesidad(UUID idEntidad, NecesidadDTO necesidad) {
    return webApiCallerService.post(
            urlNecesidades(idEntidad),
            necesidad,
            NecesidadDTO.class);
  }

  public NecesidadDTO modificarNecesidad(
          UUID idEntidad,
          UUID idNecesidad,
          NecesidadDTO necesidad) {

    return webApiCallerService.patch(
            urlNecesidades(idEntidad) + "/" + idNecesidad,
            necesidad,
            NecesidadDTO.class);
  }

  public void eliminarNecesidad(UUID idEntidad, UUID idNecesidad) {
    webApiCallerService.delete(
            urlNecesidades(idEntidad) + "/" + idNecesidad);
  }

  private String urlNecesidades(UUID idEntidad) {
    return donacionesServiceUrl
            + "/entidades/"
            + idEntidad
            + "/necesidades";
  }

  public List<DonacionDonanteDTO> obtenerDonacionesDeDonante(UUID idDonante){
    return webApiCallerService.getList(
      donacionesServiceUrl + "/donantes/" + idDonante + "/donaciones", DonacionDonanteDTO.class);
  }

  public List<CategoriaDTO> obtenerCategorias(){
    return webApiCallerService.getList(
      donacionesServiceUrl + "/categorias", CategoriaDTO.class);
  }

}
