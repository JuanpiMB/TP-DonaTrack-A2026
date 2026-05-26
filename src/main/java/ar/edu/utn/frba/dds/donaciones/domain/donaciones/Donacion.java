package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.util.List;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.EstadoDonacion;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
public class Donacion {
    private Donante donanteAsociado;
    private String descripcionGeneral;
    private List<ItemDonacion> bienesDonados;
    private EstadoDonacion estado;
    private List<HistorialEstados> historialEstados;

    public void agregarEstadoAlHistorial(HistorialEstados nuevo){
        historialEstados.add(nuevo);
    }

}
