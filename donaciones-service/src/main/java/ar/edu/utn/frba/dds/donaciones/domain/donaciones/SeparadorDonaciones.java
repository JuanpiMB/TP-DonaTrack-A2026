package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.bienes.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SeparadorDonaciones {

    public List<BienADonar> agruparBienes(List<BienADonar> bienes) {
        Map<Segmento, List<BienADonar>> grupos = bienes.stream()
                .collect(Collectors.groupingBy(Segmento::de, LinkedHashMap::new, Collectors.toList()));
        return grupos.values().stream()
                .map(SeparadorDonaciones::unir)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public List<DonacionResultante> separarDonacion(Donacion donacion) {
        return donacion.getBienesDonados().stream()
                .map(bien -> new DonacionResultante(donacion, bien))
                .collect(Collectors.toList());
    }

    private static BienADonar unir(List<BienADonar> grupo) {
        if (grupo.size() == 1) {
            return grupo.get(0);
        }
        BienADonar primero = grupo.get(0);
        int cantidad = grupo.stream().mapToInt(BienADonar::getCantidad).sum();

        Bien bien = new Bien(
                descripcionUnida(grupo),
                primero.getBien().getUnidad(),
                primero.getBien().getSubcategoria(),
                primeraFoto(grupo),
                grupo.stream().anyMatch(b -> Boolean.TRUE.equals(b.getBien().getEsPerecedero())),
                promedioPorUnidad(grupo, Bien::getPesoKg, cantidad),
                promedioPorUnidad(grupo, Bien::getVolumenM3, cantidad));

        BienADonar unido = new BienADonar();
        unido.setBien(bien);
        unido.setCantidad(cantidad);
        unido.setEsUsado(primero.getEsUsado());
        unido.setFechaDeVencimiento(primero.getFechaDeVencimiento());
        unido.setDonacion(primero.getDonacion());
        return unido;
    }

    private static String descripcionUnida(List<BienADonar> grupo) {
        return grupo.stream()
                .map(b -> b.getBien().getDescripcion().trim())
                .distinct()
                .collect(Collectors.joining(" / "));
    }

    private static String primeraFoto(List<BienADonar> grupo) {
        return grupo.stream()
                .map(b -> b.getBien().getFoto())
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }


    private static Double promedioPorUnidad(List<BienADonar> grupo, Function<Bien, Double> medida,
                                            int cantidadTotal) {
        if (grupo.stream().anyMatch(b -> medida.apply(b.getBien()) == null)) {
            return null;
        }
        double total = grupo.stream()
                .mapToDouble(b -> medida.apply(b.getBien()) * b.getCantidad())
                .sum();
        return total / cantidadTotal;
    }
    
    private record Segmento(Subcategoria subcategoria, boolean esUsado, LocalDate vencimiento,
                            String unidad) {
        static Segmento de(BienADonar bien) {
            return new Segmento(
                    bien.getBien().getSubcategoria(),
                    Boolean.TRUE.equals(bien.getEsUsado()),
                    bien.getFechaDeVencimiento(),
                    bien.getBien().getUnidad().trim().toLowerCase());
        }
    }
}
