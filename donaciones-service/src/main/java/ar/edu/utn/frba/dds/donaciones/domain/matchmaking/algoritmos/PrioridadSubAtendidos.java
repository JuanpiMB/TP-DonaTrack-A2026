package ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.NecesidadPuntuada;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Order(2)
@Data
public class PrioridadSubAtendidos implements Algoritmo {

    private final double alpha;

    public PrioridadSubAtendidos(@Value("${matchmaking.prioridad-sub-atendidos.alpha}") double alpha) {
        this.alpha = alpha;
    }

    @Override
    public String getNombre() {
        return "Prioridad a Organizaciones Sub-atendidas";
    }

    @Override
    public List<NecesidadPuntuada> evaluarDonacion(
            DonacionResultante donacionResultante,
            List<Necesidad> necesidades,
            List<EntidadBeneficiaria> entidades
    ) {
        return necesidades.stream()
                .map(necesidad -> {
                    UUID idNecesidad = necesidad.getId_necesidad();
                    UUID idEntidad = necesidad.getEntidad().getId_entidad_beneficiaria();

                    return new NecesidadPuntuada(
                            idNecesidad,
                            idEntidad,
                            calcularScore(donacionResultante, necesidad, entidades)
                    );
                })
                .filter(np -> np.score() > 0)
                .sorted()
                .limit(10)
                .toList();
    }

    private double calcularScore(
            DonacionResultante donacionResultante,
            Necesidad necesidad,
            List<EntidadBeneficiaria> entidades
    ) {
        if (donacionResultante.getSubcategoria() == null || necesidad.getBienesPedidos() == null) {
            return 0;
        }

        // Verifica si alguna necesidad pide la misma subcategoría que la donación resultante
        boolean compatible = necesidad.getBienesPedidos()
                .stream()
                .anyMatch(bp -> bp.getBienSolicitado() != null
                        && donacionResultante.getSubcategoria().equals(bp.getBienSolicitado().getSubcategoria()));

        if (!compatible) {
            return 0;
        }

        EntidadBeneficiaria entidad = entidades.stream()
                .filter(e -> e.getId_entidad_beneficiaria().equals(necesidad.getEntidad().getId_entidad_beneficiaria()))
                .findFirst()
                .orElse(null);

        if (entidad == null) {
            return 0;
        }

        Integer cantDonacionesTrimestre = entidad.getCantidadDonacionesTrimestre();

        if (cantDonacionesTrimestre == null) {
            cantDonacionesTrimestre = 0;
        }

        return 1.0 / (1.0 + alpha * cantDonacionesTrimestre);
    }
}