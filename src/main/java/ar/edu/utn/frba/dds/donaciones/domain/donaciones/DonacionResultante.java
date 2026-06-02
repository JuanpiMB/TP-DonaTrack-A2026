package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.time.LocalDate;
import java.util.List;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.EstadoDonacion;
import lombok.*;

@Data
@AllArgsConstructor
public class DonacionResultante {
    private Long idDonacion;
    private Bien bienADonar;
    private Integer cantidad;
    private Boolean esUsado;
    private LocalDate fechaDeVencimiento;
    private EstadoDonacion estado;
    private List<HistorialEstados> historialEstados;

    //----------------------------- METODOS ------------------------------

    public boolean estaVencido(){
        return fechaDeVencimiento.isBefore(LocalDate.now());
    }
    public void agregarEstadoAlHistorial(HistorialEstados nuevo){
        historialEstados.add(nuevo);
    }
}
