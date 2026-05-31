package ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.ItemDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.EntidadPuntuada;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class PrioridadSubAtendidos implements Algoritmo {

    private final double alpha = 0.1;

    @Override
    public String getNombre() {
        return "Prioridad a Organizaciones Sub-atendidos";
    }

    @Override
    public List<EntidadPuntuada> evaluarDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades) {
        return entidades.stream()
                .map(entidad -> calcularScoreSubAtendidos(donacion, entidad))
                .filter(ep -> ep.score() > 0.0)
                .sorted()
                .limit(10)
                .collect(Collectors.toList());
    }

    private EntidadPuntuada calcularScoreSubAtendidos(Donacion donacion, EntidadBeneficiaria entidad) {
        boolean esCompatible = false;
        for (ItemDonacion item : donacion.getBienesDonados()) {
            if (item.estaVencido()) continue;

            for (Necesidad necesidad : entidad.getNecesidades()) {
                if (Objects.equals(necesidad.getSubcategoria(), item.getBienADonar().getSubcategoria())) {
                    esCompatible = true;
                    break;
                }
            }
            if (esCompatible) break;
        }

        if (!esCompatible) {
            return new EntidadPuntuada(entidad, 0.0);
        }

        int cantDonacionesTrimestre = entidad.getCantidadDonacionesTrimestre();

        double score = 1.0 / (1.0 + (alpha * cantDonacionesTrimestre));

        return new EntidadPuntuada(entidad, score);
    }
}
