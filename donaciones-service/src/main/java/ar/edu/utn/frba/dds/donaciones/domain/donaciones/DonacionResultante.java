package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.time.LocalDate;
import java.util.List;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import lombok.*;

@Data
@AllArgsConstructor
public class DonacionResultante {
    private Long idDonacion;
    private BienADonar bienADonar;
    private EstadoDonacion estado;
    private List<HistorialEstados> historialEstados;

    //----------------------------- METODOS ------------------------------

    public void agregarEstadoAlHistorial(HistorialEstados nuevo){
        historialEstados.add(nuevo);
    }
}
