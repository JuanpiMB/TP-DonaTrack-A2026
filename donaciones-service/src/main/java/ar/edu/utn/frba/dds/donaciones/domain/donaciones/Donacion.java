package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import lombok.*;

@Data
public class Donacion {
    @NonNull private Long idDonacion;
    @NonNull private Long idDonanteAsociado;
    private String descripcionGeneral;
    @NonNull private List<BienADonar> bienesDonados;
    private List<DonacionResultante> donacionesResultantes = new ArrayList<>();
    private LocalDate fechaDonacion = LocalDate.now();

}
