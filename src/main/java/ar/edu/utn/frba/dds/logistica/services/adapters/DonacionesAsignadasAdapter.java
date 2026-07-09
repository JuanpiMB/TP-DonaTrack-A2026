package ar.edu.utn.frba.dds.logistica.services.adapters;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import ar.edu.utn.frba.dds.logistica.domain.EntregaPlanificable;
import ar.edu.utn.frba.dds.logistica.services.ports.IntegracionDonaciones;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class DonacionesAsignadasAdapter implements IntegracionDonaciones {

  private final DonacionRepository donacionRepository;
  private final PropuestaRepository propuestaRepository;

  public DonacionesAsignadasAdapter(DonacionRepository donacionRepository,
                                    PropuestaRepository propuestaRepository) {
    this.donacionRepository = donacionRepository;
    this.propuestaRepository = propuestaRepository;
  }

  @Override
  public List<EntregaPlanificable> obtenerAsignadas() {
    Map<Long, EntidadBeneficiaria> entidadPorDonacion = propuestaRepository.obtenerPropuestas().stream()
        .filter(propuesta -> propuesta.getEstado() == EstadoPropuesta.CONFIRMADA)
        .filter(propuesta -> propuesta.getEntidadFinal() != null)
        .collect(Collectors.toMap(
            propuesta -> propuesta.getDonacion().getIdDonacion(),
            propuesta -> propuesta.getEntidadFinal(),
            (unaEntidad, otraEntidad) -> unaEntidad));

    return donacionRepository.obtenerDonaciones().stream()
        .flatMap(donacion -> donacion.getDonacionesResultantes().stream())
        .filter(resultante -> resultante.getEstado() == EstadoDonacion.ASIGNACION_REALIZADA)
        .filter(resultante -> entidadPorDonacion.containsKey(resultante.getIdDonacion()))
        .map(resultante -> aEntregaPlanificable(resultante,
            entidadPorDonacion.get(resultante.getIdDonacion())))
        .toList();
  }

  private EntregaPlanificable aEntregaPlanificable(DonacionResultante resultante, EntidadBeneficiaria entidad) {
    Bien bien = resultante.getBienADonar().getBien();
    Integer cantidad = resultante.getBienADonar().getCantidad();
    Double pesoTotal = bien.getPesoKg() != null ? bien.getPesoKg() * cantidad : null;
    Double volumenTotal = bien.getVolumenM3() != null ? bien.getVolumenM3() * cantidad : null;
    return new EntregaPlanificable(resultante.getIdDonacion(), entidad.getDireccion(), bien.getDescripcion(),
        cantidad, entidad.getIdEntidadBeneficiaria(),
        entidad.getLatitud(), entidad.getLongitud(), pesoTotal, volumenTotal);
  }

  @Override
  public void marcarListaParaEntregar(Long idDonacion) {
    DonacionResultante resultante = donacionRepository.obtenerDonaciones().stream()
        .flatMap(donacion -> donacion.getDonacionesResultantes().stream())
        .filter(candidata -> candidata.getIdDonacion().equals(idDonacion))
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "La donación resultante no fue encontrada"));

    EstadoDonacion estadoAnterior = resultante.getEstado();
    resultante.setEstado(EstadoDonacion.LISTA_PARA_EMTREGAR);
    resultante.agregarEstadoAlHistorial(new HistorialEstados(
        estadoAnterior, EstadoDonacion.LISTA_PARA_EMTREGAR, new Date(),
        "Ruta asignada por el planificador de rutas"));
  }
}
