package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.events.DonanteRegistradoEvent;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import ar.edu.utn.frba.dds.donaciones.requests.DonanteHumanoRequest;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteJuridicoRequest;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


@Service
public class DonanteService {

  private final DonanteRepository donanteRepository;
  private final ApplicationEventPublisher publisherDonante;
  private final CuentaDonanteService cuentaDonanteService;
  private final int diasInactividad;

  public DonanteService(DonanteRepository donanteRepository,
                        ApplicationEventPublisher publisherDonante,
                        CuentaDonanteService cuentaDonanteService,
                        @Value("${donantes.inactivos.dias}") int diasInactividad) {
    this.donanteRepository = donanteRepository;
    this.publisherDonante = publisherDonante;
    this.cuentaDonanteService = cuentaDonanteService;
    this.diasInactividad = diasInactividad;
  }

  public List<Donante> obtenerDonantes() {
    return donanteRepository.findAll();
  }

  @Transactional
  public Donante crearDonante(DonanteRequest request){
    validarDonanteBody(request);
    Donante donante = request.toEntity();
    if (request.getDocumentos() != null) {
      donante.getDocumentos().addAll(request.getDocumentos());
    }
    donanteRepository.save(donante);
    publisherDonante.publishEvent(new DonanteRegistradoEvent(donante));
    return donante;
  }

  // Alta que hace el admin en el depósito: la persona todavía no tiene cuenta, así que se le
  // crea una y le llega la clave temporal por correo (en vez del correo de bienvenida)
  @Transactional
  public Donante crearDonanteConCuenta(DonanteRequest request) {
    validarDonanteBody(request);
    Donante donante = request.toEntity();
    if (request.getDocumentos() != null) {
      donante.getDocumentos().addAll(request.getDocumentos());
    }
    String correo = CuentaDonanteService.correoDe(donante);
    if (donanteRepository.findByEmail(correo, TipoContacto.EMAIL).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya hay un donante con ese correo");
    }
    donanteRepository.save(donante);
    cuentaDonanteService.crearCuenta(donante);
    return donante;
  }

  /*public Donante modificarDonante(DonanteRequest request, UUID id){
    this.validarDonanteBody(request);
    this.validarId(id);
    Donante donante = obtenerDonantePorId(id);
    Donante donanteNuevo = request.toEntity();
    return donanteRepository.(donante, donanteNuevo);
  }*/

  public Donante obtenerDonantePorId(UUID id) {
    validarId(id);
    return donanteRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "El donante no fue encontrado"));
  }

  public Donante eliminarDonante(UUID id) {
      validarId(id);
      Donante donanteEliminado = obtenerDonantePorId(id);
      donanteRepository.delete(donanteEliminado);
      return donanteEliminado;
    }

  // Donantes que llevan diasInactividad sin donar (o desde el alta si nunca donaron)
  // y a los que todavía no se les avisó en este período de inactividad.
  public List<Donante> obtenerDonantesInactivos() {

    LocalDate hoy = LocalDate.now();

    return donanteRepository.findAll()
            .stream()
            .filter(donante -> donante.debeNotificarseInactividad(hoy, diasInactividad))
            .toList();
  }

  @Transactional
  public void marcarInactividadNotificada(Donante donante) {
    donante.marcarInactividadNotificada(LocalDate.now());
    donanteRepository.save(donante);
  }


    private void validarId(UUID id) {
      if (id == null) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del donante debe ser mayor a cero");
      }
    }

  private void validarDonanteBody(DonanteRequest request) {
    if (request == null) {
      throw new IllegalArgumentException("El cuerpo de la petición no puede ser nulo");
    }

    switch (request) {
      case DonanteHumanoRequest humano -> {
        if (humano.getNombre() == null || humano.getNombre().isBlank()) {
          throw new IllegalArgumentException("El nombre es obligatorio para donantes humanos");
        }
      }
      case DonanteJuridicoRequest juridico -> {
        if (juridico.getRazonSocial() == null || juridico.getRazonSocial().isBlank()) {
          throw new IllegalArgumentException("La razón social es obligatoria");
        }
        if (juridico.getTipoOrganizacion() == null) {
          throw new IllegalArgumentException("El tipo de organización es obligatorio");
        }
        if (juridico.getRubro() == null || juridico.getRubro().isBlank()) {
          throw new IllegalArgumentException("El rubro es obligatorio");
        }
      }
      default -> throw new IllegalArgumentException("Tipo de donante no soportado");
    }
  }
}
