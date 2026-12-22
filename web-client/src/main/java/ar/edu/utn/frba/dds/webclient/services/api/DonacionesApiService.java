
package ar.edu.utn.frba.dds.webclient.services.api;

import ar.edu.utn.frba.dds.webclient.dto.PaginaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.*;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class DonacionesApiService {

  private static final int DONANTES_POR_PEDIDO = 50;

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

  public CategoriaDTO crearCategoria(String nombre) {
    return webApiCallerService.post(
            donacionesServiceUrl + "/categorias", Map.of("nombre", nombre), CategoriaDTO.class);
  }

  public SubcategoriaDTO crearSubcategoria(UUID idCategoria, String nombre) {
    return webApiCallerService.post(
            donacionesServiceUrl + "/categorias/" + idCategoria + "/subcategorias",
            Map.of("nombre", nombre), SubcategoriaDTO.class);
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


  // Solo con demo.simular-periodos prendido en donaciones-service
  public void simularFinDePeriodo(UUID idEntidad, UUID idNecesidad) {
    webApiCallerService.post(donacionesServiceUrl + "/entidades/" + idEntidad + "/necesidades/"
        + idNecesidad + "/fin-de-periodo", Map.of(), Object.class);
  }

  public ResultadoMatchmakingDTO ejecutarMatchmaking() {
    return webApiCallerService.post(
        donacionesServiceUrl + "/administrador/matchmaking", Map.of(), ResultadoMatchmakingDTO.class);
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

  public EntidadDTO obtenerEntidad(UUID idEntidad) {
    return webApiCallerService.get(
        donacionesServiceUrl + "/entidades/" + idEntidad,
        EntidadDTO.class);
  }

  public void actualizarDonante(UUID idDonante, DonantePerfilCambioDTO cambios) {
    webApiCallerService.patch(
        donacionesServiceUrl + "/donantes/" + idDonante, cambios, DonantePerfilDTO.class);
  }

  public void actualizarEntidad(UUID idEntidad, String razonSocial, String direccion) {
    webApiCallerService.patch(
        donacionesServiceUrl + "/entidades/" + idEntidad,
        Map.of("razonSocial", razonSocial, "direccion", direccion), EntidadDTO.class);
  }

  public List<RepresentanteDTO> obtenerRepresentantes(UUID idEntidad) {
    return webApiCallerService.getList(urlRepresentantes(idEntidad), RepresentanteDTO.class);
  }

  public void crearRepresentante(UUID idEntidad, RepresentanteNuevoDTO representante) {
    webApiCallerService.post(urlRepresentantes(idEntidad), representante, Object.class);
  }

  public void modificarRepresentante(UUID idEntidad, UUID idRepresentante,
                                     RepresentanteNuevoDTO representante) {
    webApiCallerService.patch(
        urlRepresentantes(idEntidad) + "/" + idRepresentante, representante, Object.class);
  }

  public void eliminarRepresentante(UUID idEntidad, UUID idRepresentante) {
    webApiCallerService.delete(urlRepresentantes(idEntidad) + "/" + idRepresentante);
  }

  private String urlRepresentantes(UUID idEntidad) {
    return donacionesServiceUrl + "/entidades/" + idEntidad + "/representantes";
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

  public PaginaDTO<DonanteResumenDTO> buscarDonantes(String buscar, int pagina) {
    String url = UriComponentsBuilder.fromUriString(donacionesServiceUrl + "/donantes")
        .queryParam("buscar", "{buscar}")
        .queryParam("pagina", "{pagina}")
        .encode()
        .buildAndExpand(Objects.requireNonNullElse(buscar, ""), pagina)
        .toUriString();
    return webApiCallerService.getPagina(url, DonanteResumenDTO.class);
  }

  public List<DonanteResumenDTO> obtenerDonantesPorIds(Collection<UUID> ids) {
    List<UUID> distintos = ids.stream().distinct().toList();
    List<DonanteResumenDTO> donantes = new ArrayList<>();
    for (int desde = 0; desde < distintos.size(); desde += DONANTES_POR_PEDIDO) {
      List<UUID> tanda = distintos.subList(desde, Math.min(desde + DONANTES_POR_PEDIDO, distintos.size()));
      String url = UriComponentsBuilder.fromUriString(donacionesServiceUrl + "/donantes")
          .queryParam("ids", tanda.stream().map(UUID::toString).collect(Collectors.joining(",")))
          .queryParam("tamanio", tanda.size())
          .toUriString();
      donantes.addAll(webApiCallerService.getPagina(url, DonanteResumenDTO.class).getContenido());
    }
    return donantes;
  }

  // Alta hecha por el administrador: donaciones le crea la cuenta y le manda la clave temporal
  public DonanteDTO registrarDonanteConCuenta(DonanteNuevoDTO donante) {
    return webApiCallerService.post(
        donacionesServiceUrl + "/administrador/donantes", donante, DonanteDTO.class);
  }

  public EstadoImportacionDTO importarDonantes(MultipartFile archivo) {
    return webApiCallerService.postArchivo(
        donacionesServiceUrl + "/administrador/donantes/importar", "archivo", archivo,
        EstadoImportacionDTO.class);
  }

  public Optional<EstadoImportacionDTO> importacionActual() {
    return webApiCallerService.getOpcional(
        donacionesServiceUrl + "/administrador/donantes/importaciones/actual",
        EstadoImportacionDTO.class);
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

  // Cada clave es "foto_N", con N la posición del bien en la donación
  public DonacionDTO crearDonacion(DonacionNuevaDTO donacion, Map<String, MultipartFile> fotos) {
    if (fotos.isEmpty()) {
      return crearDonacion(donacion);
    }
    return webApiCallerService.postDatosConArchivos(
        donacionesServiceUrl + "/donaciones", "donacion", donacion, fotos, DonacionDTO.class);
  }

  // Lo que carga el donante: queda pendiente hasta que el admin confirma que llegó al depósito
  public void cargarDonacionPendiente(DonacionNuevaDTO donacion) {
    webApiCallerService.post(urlPendientes(), donacion, Object.class);
  }

  // Cada clave es "foto_N", con N la posición del bien en la donación
  public void cargarDonacionPendiente(DonacionNuevaDTO donacion, Map<String, MultipartFile> fotos) {
    if (fotos.isEmpty()) {
      cargarDonacionPendiente(donacion);
      return;
    }
    webApiCallerService.postDatosConArchivos(urlPendientes(), "donacion", donacion, fotos, Object.class);
  }

  public List<DonacionPendienteDTO> obtenerDonacionesPendientes() {
    return webApiCallerService.getList(urlPendientes(), DonacionPendienteDTO.class);
  }

  public List<DonacionPendienteDTO> obtenerMisDonacionesPendientes() {
    return webApiCallerService.getList(urlPendientes() + "/mias", DonacionPendienteDTO.class);
  }

  public void aceptarDonacionPendiente(UUID idPendiente) {
    webApiCallerService.post(urlPendientes() + "/" + idPendiente + "/aceptar", Map.of(), Object.class);
  }

  public void rechazarDonacionPendiente(UUID idPendiente) {
    webApiCallerService.delete(urlPendientes() + "/" + idPendiente);
  }

  private String urlPendientes() {
    return donacionesServiceUrl + "/donaciones/pendientes";
  }

}
