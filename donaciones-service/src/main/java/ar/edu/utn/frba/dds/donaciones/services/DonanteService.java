package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.repositories.DonanteRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.util.List;
import java.util.UUID;

import ar.edu.utn.frba.dds.donaciones.requests.DonacionRequest;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteHumanoRequest;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteJuridicoRequest;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DonanteService {

  private final DonanteRepository donanteRepository;

  public DonanteService(DonanteRepository donanteRepository) {
    this.donanteRepository = donanteRepository;
  }

  public List<Donante> obtenerDonantes() {
    return donanteRepository.obtenerDonantes();
  }

  public Donante crearDonante(DonanteRequest request){
    validarDonanteBody(request);
    Donante donante = request.toEntity();
    return donanteRepository.guardarDonante(donante);
  }

  public Donante obtenerDonante(UUID id) {
    validarId(id);
    return donanteRepository.buscarDonantePorId(id);
  }

    public Donante eliminarDonante(UUID id) {
      validarId(id);
      return donanteRepository.eliminarDonante(id);
    }

  public List<Donante> obtenerDonantesInactivos() {

    LocalDate hoy = LocalDate.now();

    return donanteRepository.obtenerDonantes()
            .stream()
            .filter(donante -> donante.getUltimaDonacion() != null)
            .filter(donante -> {
              long dias = ChronoUnit.DAYS.between(
                      (Temporal) donante.getUltimaDonacion(),
                      hoy
              );

              return dias >= 20;
            })
            .toList();
  }

  private void validarDonanteBody(DonanteRequest request) {
    if (request == null) {
      throw new IllegalArgumentException("El cuerpo de la petición no puede ser nulo");
    }
    if (request.getContacto() == null) {
      throw new IllegalArgumentException("El email de contacto es obligatorio");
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

  public Donante modificarDonante(DonanteRequest request){
    this.validarDonanteBody(request);
    Donante donante = request.toEntity();
    return donanteRepository.modificarDonante(donante);
  }

    private void validarId(UUID id) {
      if (id == null) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del donante debe ser mayor a cero");
      }
    }

    // TODO
   // FALTA CREAR Y MODIFICAR

}
