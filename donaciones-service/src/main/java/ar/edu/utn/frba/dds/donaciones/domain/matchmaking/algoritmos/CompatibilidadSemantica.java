package ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.NecesidadPuntuada;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import lombok.Data;
import lombok.NonNull;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
public class CompatibilidadSemantica implements Algoritmo {

    @NonNull private final double pesoTextual = 0.40;
    @NonNull private final double pesoVolumen = 0.40;
    @NonNull private final double pesoTipo = 0.20;

    @Override
    public String getNombre() {
        return "Compatibilidad Semántica";
    }

    @Override
    public List<NecesidadPuntuada> evaluarDonacion(
            DonacionResultante donacionResultante,
            List<Necesidad> necesidades,
            List<EntidadBeneficiaria> entidades
    ) {
        return necesidades.stream()
                .filter(n -> n.getSubcategoria() != null && n.getSubcategoria().equals(donacionResultante.getSubcategoria()))
                .map(necesidad -> new NecesidadPuntuada(necesidad, calcularScore(donacionResultante, necesidad)))
                .filter(np -> np.score() > 0)
                .sorted()
                .limit(10)
                .toList();
    }

    private BienPedido buscarBienCompatible(DonacionResultante donacionResultante, Necesidad necesidad) {
        if (necesidad.getBienesPedidos() == null || donacionResultante.getSubcategoria() == null) {
            return null;
        }

        return necesidad.getBienesPedidos()
                .stream()
                .filter(bp -> bp.getBienSolicitado() != null
                        && donacionResultante.getSubcategoria().equals(bp.getBienSolicitado().getSubcategoria()))
                .findFirst()
                .orElse(null);
    }

    private double calcularScore(DonacionResultante donacionResultante, Necesidad necesidad) {
        BienPedido bienCompatible = buscarBienCompatible(donacionResultante, necesidad);
        if (bienCompatible == null) {
            return 0;
        }

        // 1. Construir descripción consolidada del lote de bienes donados
        String descripcionDonacion = donacionResultante.getBienesADonar() != null ? donacionResultante.getBienesADonar().stream()
                                                                                    .map(b -> b.getBien() != null ? b.getBien().getDescripcion() : null)
                                                                                    .filter(Objects::nonNull)
                                                                                    .distinct()
                                                                                    .collect(Collectors.joining(", ")) : "";

        if (descripcionDonacion.isBlank() && donacionResultante.getSubcategoria() != null) {
            descripcionDonacion = donacionResultante.getSubcategoria().getNombre();
        }

        // 2. Sumar cantidad total acumulada de la donación resultante
        int cantidadTotalDonada = donacionResultante.getBienesADonar() != null ? donacionResultante.getBienesADonar().stream()
                                                                                 .mapToInt(b -> b.getCantidad() != null ? b.getCantidad() : 0)
                                                                                 .sum() : 0;

        double v1 = calcularSimilitudTextual(descripcionDonacion, necesidad.getDescripcion() != null ? necesidad.getDescripcion() : "");
        double v2 = calcularCoberturaVolumen(cantidadTotalDonada, bienCompatible.getCantidadSolicitada());
        double v3 = necesidad.isEsExtraordinaria() ? 1.0 : 0.5;

        return pesoTextual * v1 + pesoVolumen * v2 + pesoTipo * v3;
    }

    private double calcularSimilitudTextual(String nombre, String desc) {
        int distancia = obtenerDistanciaLevenshtein(nombre, desc);
        int maxLen = Math.max(nombre.length(), desc.length());
        if (maxLen == 0) return 1.0;
        return 1.0 - ((double) distancia / maxLen);
    }

    private double calcularCoberturaVolumen(int cantDonada, int cantRequerida) {
        if (cantRequerida == 0) return 0.0;
        double ratio = (double) cantDonada / cantRequerida;
        return (ratio <= 1.0) ? ratio : (1.0 / ratio);
    }

    private int obtenerDistanciaLevenshtein(String s1, String s2) {
        int[] cost = new int[s2.length() + 1];
        for (int i = 0; i <= s1.length(); i++) {
            int lastValue = i;
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) {
                    cost[j] = j;
                } else {
                    if (j > 0) {
                        int newValue = cost[j - 1];
                        if (s1.charAt(i - 1) != s2.charAt(j - 1)) {
                            newValue = Math.min(Math.min(newValue, lastValue), cost[j]) + 1;
                        }
                        cost[j - 1] = lastValue;
                        lastValue = newValue;
                    }
                }
            }
            if (i > 0) cost[s2.length()] = lastValue;
        }
        return cost[s2.length()];
    }
}