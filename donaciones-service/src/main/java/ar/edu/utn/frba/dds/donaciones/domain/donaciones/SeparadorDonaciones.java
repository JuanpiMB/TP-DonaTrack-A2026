package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class SeparadorDonaciones {
    public List<DonacionResultante> separarDonacion(Donacion donacion) {
        List<DonacionResultante> donaciones = new ArrayList<>();

        donacion.getBienesDonados().forEach(bienADonar -> {
            DonacionResultante donacionResultante= new DonacionResultante(
                    donacion.getIdDonacion(),
                    bienADonar,
                    EstadoDonacion.EN_DEPOSITO,
                    new ArrayList<>());

                    donaciones.add(donacionResultante);
                    donacion.getDonacionesResultantes().add(donacionResultante);
                }
        );
        return donaciones;
    }
}
