package ar.edu.utn.frba.dds.logistica.domain.entrega;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "historial_estado_entrega")
public class HistorialEstadoEntrega {
    private EstadoEntrega estado;
    private LocalDateTime fechaHora;
}