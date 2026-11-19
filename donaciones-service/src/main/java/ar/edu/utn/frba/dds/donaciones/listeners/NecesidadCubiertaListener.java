package ar.edu.utn.frba.dds.donaciones.listeners;

import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.NecesidadPuntuada;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.events.DonacionResultanteCambioEstadoEvent;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class NecesidadCubiertaListener {

    private final PropuestaRepository propuestaRepository;
    private final NecesidadRepository necesidadRepository;

    // BEFORE_COMMIT: lo recibido se suma en la misma transacción que el paso a ENTREGADA
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void acreditarEnLaNecesidad(DonacionResultanteCambioEstadoEvent evento) {
        DonacionResultante resultante = evento.resultante();
        if (resultante.getEstado() != EstadoDonacion.ENTREGADA) {
            return;
        }

        Integer cantidad = resultante.getBienADonar() != null
                ? resultante.getBienADonar().getCantidad()
                : null;
        Optional<Necesidad> necesidad = necesidadQueMotivoLaAsignacion(resultante);
        Optional<BienPedido> bienPedido = necesidad.flatMap(n -> bienPedidoDe(n, resultante));

        if (cantidad == null || bienPedido.isEmpty()) {
            System.out.println("[NECESIDADES] La donación " + resultante.getId_donacion_resultante()
                    + " se entregó pero no se encontró una necesidad donde acreditarla.");
            return;
        }

        necesidad.get().ponerAlDia(LocalDate.now());
        bienPedido.get().registrarAporte(cantidad);
        necesidadRepository.save(necesidad.get());
    }

    // La necesidad de la entidad elegida que figuraba en la propuesta; si hay varias, la de mayor
    // puntaje sumando todos los rankings
    private Optional<Necesidad> necesidadQueMotivoLaAsignacion(DonacionResultante resultante) {
        Optional<PropuestaAsignacion> propuesta = propuestaRepository
                .findByIdDonacionResultante(resultante.getId_donacion_resultante()).stream()
                .filter(p -> p.getEstado() == EstadoPropuesta.CONFIRMADA && p.getEntidadFinal() != null)
                .findFirst();
        if (propuesta.isEmpty() || propuesta.get().getPosiblesRankings() == null) {
            return Optional.empty();
        }

        UUID idEntidad = propuesta.get().getEntidadFinal().getId_entidad_beneficiaria();
        return propuesta.get().getPosiblesRankings().stream()
                .filter(ranking -> ranking.getNecesidades() != null)
                .flatMap(ranking -> ranking.getNecesidades().stream())
                .filter(puntuada -> idEntidad.equals(puntuada.idEntidad()))
                .collect(Collectors.groupingBy(NecesidadPuntuada::idNecesidad,
                        Collectors.summingDouble(NecesidadPuntuada::score)))
                .entrySet().stream()
                .sorted(Map.Entry.<UUID, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .map(necesidadRepository::findById)
                .flatMap(Optional::stream)
                .findFirst();
    }

    private Optional<BienPedido> bienPedidoDe(Necesidad necesidad, DonacionResultante resultante) {
        if (necesidad.getBienesPedidos() == null || necesidad.getBienesPedidos().isEmpty()) {
            return Optional.empty();
        }
        return necesidad.getBienesPedidos().stream()
                .filter(pedido -> pedido.getBienSolicitado() != null
                        && resultante.getSubcategoria() != null
                        && resultante.getSubcategoria().equals(pedido.getBienSolicitado().getSubcategoria()))
                .findFirst()
                .or(() -> Optional.of(necesidad.getBienesPedidos().get(0)));
    }
}
