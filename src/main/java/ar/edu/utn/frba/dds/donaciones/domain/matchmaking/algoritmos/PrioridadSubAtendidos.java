package ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.ItemDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.EntidadPuntuada;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.NecesidadPuntuada;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.services.EntidadBeneficiariaService;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class PrioridadSubAtendidos implements Algoritmo {

    private final double alpha = 0.1;

    @Override
    public String getNombre() {
        return "Prioridad a Organizaciones Sub-atendidas";
    }

    @Override
    public List<NecesidadPuntuada> evaluarItemDonacion(ItemDonacion itemDonacion, List<Necesidad> necesidades, List<EntidadBeneficiaria> entidades) {
        return necesidades.stream()
                .map(necesidad -> new NecesidadPuntuada(necesidad, calcularScore(itemDonacion, necesidad, entidades)))
                .filter(np -> np.score() > 0)
                .sorted()
                .limit(10)
                .toList();
    }

    public List<EntidadPuntuada> transformarAEntidades(List<NecesidadPuntuada> necesidadesPuntuadas) {
        EntidadBeneficiariaRepository entidadBeneficiariaRepository = new EntidadBeneficiariaRepository();
        return necesidadesPuntuadas.stream()
                .map(np -> {EntidadBeneficiaria entidad =
                        entidadBeneficiariaRepository.buscarEntidadPorId(np.necesidad().getIdEntidad());

                    return new EntidadPuntuada(entidad, np.score());})
                .toList();
    }

    private double calcularScore(
            ItemDonacion itemDonacion,
            Necesidad necesidad,
            List<EntidadBeneficiaria> entidades) {

        EntidadBeneficiaria entidad = entidades.stream()
                .filter(e -> e.getIdEntidadBeneficiaria().equals(necesidad.getIdEntidad()))
                .findFirst()
                .orElse(null);

        if (entidad == null) {
            return 0;
        }

        int cantDonacionesTrimestre = entidad.getCantidadDonacionesTrimestre();

        return 1.0 / (1.0 + alpha * cantDonacionesTrimestre);
    }
}