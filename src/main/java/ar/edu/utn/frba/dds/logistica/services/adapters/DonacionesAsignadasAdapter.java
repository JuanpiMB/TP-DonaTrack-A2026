package ar.edu.utn.frba.dds.logistica.services.adapters;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import ar.edu.utn.frba.dds.logistica.domain.EntregaPlanificable;
import ar.edu.utn.frba.dds.logistica.services.ports.DonacionesAsignadasPort;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DonacionesAsignadasAdapter implements DonacionesAsignadasPort {

  private final DonacionRepository donacionRepository;
  private final PropuestaRepository propuestaRepository;

  public DonacionesAsignadasAdapter(DonacionRepository donacionRepository,
                                    PropuestaRepository propuestaRepository) {
    this.donacionRepository = donacionRepository;
    this.propuestaRepository = propuestaRepository;
  }

  @Override
  public List<EntregaPlanificable> obtenerAsignadas() {
    Map<Long, String> direccionPorDonacion = propuestaRepository.obtenerPropuestas().stream()
        .filter(propuesta -> propuesta.getEstado() == EstadoPropuesta.CONFIRMADA)
        .filter(propuesta -> propuesta.getEntidadFinal() != null)
        .collect(Collectors.toMap(
            propuesta -> propuesta.getDonacion().getIdDonacion(),
            propuesta -> propuesta.getEntidadFinal().getDireccion(),
            (unaDireccion, otraDireccion) -> unaDireccion));

    return donacionRepository.obtenerDonaciones().stream()
        .flatMap(donacion -> donacion.getDonacionesResultantes().stream())
        .filter(resultante -> resultante.getEstado() == EstadoDonacion.ASIGNACION_REALIZADA)
        .filter(resultante -> direccionPorDonacion.containsKey(resultante.getIdDonacion()))
        .map(resultante -> aEntregaPlanificable(resultante,
            direccionPorDonacion.get(resultante.getIdDonacion())))
        .toList();
  }

  private EntregaPlanificable aEntregaPlanificable(DonacionResultante resultante, String direccion) {
    String descripcion = resultante.getBienADonar().getBien().getDescripcion();
    Integer cantidad = resultante.getBienADonar().getCantidad();
    return new EntregaPlanificable(resultante.getIdDonacion(), direccion, descripcion, cantidad);
  }
}
