package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.time.LocalDate;
import java.util.List;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import lombok.*;

@Data
public class Donacion {
    @NonNull private Long idDonacion;
    @NonNull private Long idDonanteAsociado;
    private String descripcionGeneral;
    @NonNull private List<DonacionResultante> bienesDonados;
    private LocalDate fechaDonacion = LocalDate.now();

}
