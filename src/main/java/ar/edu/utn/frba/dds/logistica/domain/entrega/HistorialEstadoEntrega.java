package ar.edu.utn.frba.dds.logistica.domain.entrega;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class HistorialEstadoEntrega {
    EstadoEntrega estado;
    LocalDateTime fechaHora;
}
