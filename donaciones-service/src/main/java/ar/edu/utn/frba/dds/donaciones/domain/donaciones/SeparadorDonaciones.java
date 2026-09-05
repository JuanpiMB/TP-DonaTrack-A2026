package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SeparadorDonaciones {

    public List<DonacionResultante> separarDonacion(Donacion donacion) {
        return donacion.getBienesDonados().stream()
                .map(bien -> new DonacionResultante(donacion, bien))
                .collect(Collectors.toList());
    }
}