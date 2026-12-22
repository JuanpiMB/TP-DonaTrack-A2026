package ar.edu.utn.frba.dds.logistica.domain.entrega;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import dev.morphia.annotations.Embedded;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embedded
public class HistorialEstadoEntrega {
    private EstadoEntrega estado;
    private LocalDateTime fechaHora;
}