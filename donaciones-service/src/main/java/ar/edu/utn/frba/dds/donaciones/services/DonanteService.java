package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.dto.DonanteResumenDTO;
import ar.edu.utn.frba.dds.donaciones.dto.PaginaDTO;
import ar.edu.utn.frba.dds.donaciones.events.DonanteRegistradoEvent;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;
import ar.edu.utn.frba.dds.donaciones.exceptions.SolicitudInvalidaException;
import ar.edu.utn.frba.dds.donaciones.requests.DonantePerfilRequest;

import ar.edu.utn.frba.dds.donaciones.requests.DonanteHumanoRequest;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteJuridicoRequest;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


@Service
public class DonanteService {

  private static final int TAMANIO_MAXIMO = 50;
  private static final Pattern PARECE_DOCUMENTO = Pattern.compile("[\\d.\\-\\s]+");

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

  public PaginaDTO<DonanteResumenDTO> buscarDonantes(String buscar, List<UUID> ids,
                                                     int pagina, int tamanio) {
    validarBusqueda(buscar, ids, pagina, tamanio);
    Pageable paginado = PageRequest.of(pagina, tamanio);

    Page<Donante> donantes;
    if (ids != null) {
      donantes = ids.isEmpty() ? Page.empty(paginado) : donanteRepository.buscarPorIds(ids, paginado);
    } else if (buscar != null && !buscar.isBlank()) {
      String texto = buscar.trim();
      String digitos = texto.replaceAll("\\D", "");
      boolean esDocumento = PARECE_DOCUMENTO.matcher(texto).matches() && !digitos.isEmpty();
      donantes = donanteRepository.buscarPorNombreODocumento(texto, esDocumento ? digitos : null, paginado);
    } else {
      donantes = donanteRepository.listarPorNombre(paginado);
    }

    return new PaginaDTO<>(
        donantes.getContent().stream().map(this::resumen).toList(),
        donantes.getNumber(),
        donantes.getSize(),
        donantes.getTotalElements(),
        donantes.getTotalPages());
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

  @Transactional
  public Donante actualizarPerfil(UUID id, DonantePerfilRequest request) {
    Donante donante = obtenerDonantePorId(id);
    Map<String, String> errores = new LinkedHashMap<>();

    if (donante.getTipo() == TipoDonante.HUMANO) {
      obligatorio(errores, "nombre", request.nombre(), "Ingresá tu nombre completo.");
      if (request.fechaDeNacimiento() != null
          && request.fechaDeNacimiento().isAfter(LocalDate.now().minusYears(18))) {
        errores.put("fechaDeNacimiento", "Tenés que ser mayor de 18 años.");
      }
    } else {
      obligatorio(errores, "razonSocial", request.razonSocial(), "Ingresá la razón social.");
      if (request.tipoOrganizacion() == null) {
        errores.put("tipoOrganizacion", "Elegí el tipo de organización.");
      }
      obligatorio(errores, "rubro", request.rubro(), "Ingresá el rubro.");
    }

    TipoContacto medio = request.medioPredeterminado() != null
        ? request.medioPredeterminado() : TipoContacto.EMAIL;
    if (medio == TipoContacto.SMS && vacio(request.telefono())) {
      errores.put("telefono", "Cargá un teléfono para recibir avisos por SMS.");
    }
    if (medio == TipoContacto.WHATSAPP && vacio(request.whatsapp())) {
      errores.put("whatsapp", "Cargá un WhatsApp para recibir avisos por ese medio.");
    }
    if (!errores.isEmpty()) {
      throw new SolicitudInvalidaException(errores);
    }

    if (donante.getTipo() == TipoDonante.HUMANO) {
      Date nacimiento = request.fechaDeNacimiento() == null ? null
          : Date.from(request.fechaDeNacimiento().atStartOfDay(ZoneId.systemDefault()).toInstant());
      donante.actualizarDatosPersonales(request.nombre().trim(), limpio(request.genero()),
          nacimiento, limpio(request.direccion()));
    } else {
      donante.actualizarDatosDeOrganizacion(request.razonSocial().trim(),
          request.tipoOrganizacion(), request.rubro().trim());
    }
    donante.actualizarContactos(request.telefono(), request.whatsapp(), medio);
    return donanteRepository.save(donante);
  }

  private static void obligatorio(Map<String, String> errores, String campo, String valor,
                                  String mensaje) {
    if (vacio(valor)) {
      errores.put(campo, mensaje);
    }
  }

  private static boolean vacio(String valor) {
    return valor == null || valor.isBlank();
  }

  private static String limpio(String valor) {
    return vacio(valor) ? null : valor.trim();
  }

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

  private void validarBusqueda(String buscar, List<UUID> ids, int pagina, int tamanio) {
    if (pagina < 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La página no puede ser negativa");
    }
    if (tamanio < 1 || tamanio > TAMANIO_MAXIMO) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          "El tamaño de página tiene que estar entre 1 y " + TAMANIO_MAXIMO);
    }
    if (ids != null && buscar != null && !buscar.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se busca por texto o por ids, no las dos cosas");
    }
    if (ids != null && ids.size() > TAMANIO_MAXIMO) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          "Se pueden pedir hasta " + TAMANIO_MAXIMO + " ids por vez");
    }
  }

  private DonanteResumenDTO resumen(Donante donante) {
    return new DonanteResumenDTO(
        donante.getId(),
        donante.getTipo(),
        donante.getNombre(),
        donante.getRazonSocial(),
        donante.getDocumentos().stream().findFirst().orElse(null));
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
