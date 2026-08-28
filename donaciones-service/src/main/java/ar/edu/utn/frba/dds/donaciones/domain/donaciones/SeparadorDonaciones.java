package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class SeparadorDonaciones {

    private record ClaveAgrupamiento(
            Subcategoria subcategoria,
            LocalDate fechaVencimiento,
            Boolean esUsado
    ) {}

    public List<DonacionResultante> separarDonacion(Donacion donacion) {

        // 1. Agrupar los bienes que comparten: misma Subcategoría + misma Fecha Vencimiento + mismo Estado (Usado/Nuevo)
        Map<ClaveAgrupamiento, List<BienADonar>> grupos = donacion.getBienesDonados().stream()
                .collect(Collectors.groupingBy(bienADonar -> new ClaveAgrupamiento(
                        bienADonar.getBien().getSubcategoria(),
                        bienADonar.getFechaDeVencimiento(),
                        bienADonar.getEsUsado()
                )));

        List<DonacionResultante> resultantes = new ArrayList<>();

        // 2. Por cada grupo compatible, crear 1 única DonacionResultante que contenga la lista de esos bienes
        grupos.forEach((clave, listaDeBienes) -> {
            DonacionResultante resultante = new DonacionResultante(
                    donacion,
                    clave.subcategoria(),
                    listaDeBienes
            );
            resultantes.add(resultante);
        });

        return resultantes;
    }
}