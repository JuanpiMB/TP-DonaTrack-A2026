package ar.edu.utn.frba.dds.donaciones.domain.matchmaking.algoritmos;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.ItemDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.EntidadPuntuada;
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
        public List<EntidadPuntuada> evaluarDonacion(Donacion donacion, List<EntidadBeneficiaria> entidades) {
            return entidades.stream()
                    .map(entidad -> calcularScoreParaEntidad(donacion, entidad))
                    .filter(entidadPuntuada -> entidadPuntuada.score() > 0.0)
                    .sorted()
                    .limit(10)
                    .collect(Collectors.toList());
        }

    private EntidadPuntuada calcularScoreParaEntidad(Donacion donacion, EntidadBeneficiaria entidad) {
        double sumaScoresBienes = 0.0;
        int itemsValidosContados = 0;

        for (ItemDonacion item : donacion.getBienesDonados()) {

            if (item.estaVencido()) {
                continue;
            }

            itemsValidosContados++;
            double maxScoreParaEsteItem = 0.0;

            for (Necesidad necesidad : entidad.getNecesidades()) {

                if (Objects.equals(necesidad.getSubcategoria(), item.getBienADonar().getSubcategoria())) {

                    double v1 = calcularSimilitudTextual(item.getBienADonar().getSubcategoria().getNombre(), necesidad.getDescripcion());
                    double v2 = calcularCoberturaVolumen(item.getCantidad(), necesidad.getCantidadSolicitada());
                    double v3 = necesidad.isEsExtraordinaria() ? 1.0 : 0.5;

                    double scoreNecesidad = (pesoTextual * v1) + (pesoVolumen * v2) + (pesoTipo * v3);

                    if (scoreNecesidad > maxScoreParaEsteItem) {
                        maxScoreParaEsteItem = scoreNecesidad;
                    }
                }
            }
            sumaScoresBienes += maxScoreParaEsteItem;
        }

        double scoreFinalEntidad = (itemsValidosContados > 0) ? (sumaScoresBienes / itemsValidosContados) : 0.0;
        return new EntidadPuntuada(entidad, scoreFinalEntidad);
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
            // Implementación estándar de la distancia de Levenshtein (simplificada para el ejemplo)
            int[] cost = new int[s2.length() + 1];
            for (int i = 0; i <= s1.length(); i++) {
                int lastValue = i;
                for (int j = 0; j <= s2.length(); j++) {
                    if (i == 0) cost[j] = j;
                    else {
                        if (j > 0) {
                            int newValue = cost[j - 1];
                            if (s1.charAt(i - 1) != s2.charAt(j - 1))
                                newValue = Math.min(Math.min(newValue, lastValue), cost[j]) + 1;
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

