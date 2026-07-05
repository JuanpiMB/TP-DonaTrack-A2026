package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import ar.edu.utn.frba.dds.incentivos.services.ActividadDonacion;
import ar.edu.utn.frba.dds.incentivos.services.ProveedorActividadDonante;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ActividadDonanteAdapter implements ProveedorActividadDonante {

  private final DonacionRepository donacionRepository;
  private final PropuestaRepository propuestaRepository;

  public ActividadDonanteAdapter(DonacionRepository donacionRepository,
                                 PropuestaRepository propuestaRepository) {
    this.donacionRepository = donacionRepository;
    this.propuestaRepository = propuestaRepository;
  }

  @Override
  public List<ActividadDonacion> obtenerActividad(Long donanteId) {
    return donacionRepository.obtenerDonaciones().stream()
        .filter(donacion -> donanteId.equals(donacion.getIdDonanteAsociado()))
        .map(donacion -> new ActividadDonacion(
            donacion.getFechaDonacion(),
            donacion.getBienesDonados().stream().mapToInt(BienADonar::getCantidad).sum(),
            entidadesAsignadasDe(donacion)))
        .toList();
  }

  private Set<Long> entidadesAsignadasDe(Donacion donacion) {
    return propuestaRepository.obtenerPropuestas().stream()
        .filter(propuesta -> propuesta.getEstado() == EstadoPropuesta.CONFIRMADA
            && propuesta.getEntidadFinal() != null)
        .filter(propuesta -> propuesta.getDonacion().getIdDonacion().equals(donacion.getIdDonacion()))
        .map(propuesta -> propuesta.getEntidadFinal().getIdEntidadBeneficiaria())
        .collect(Collectors.toSet());
  }
}
