package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.time.OffsetDateTime;
import lombok.Data;

@Data
public class HistorialEstadoDTO {
    private String estadoAnterior;
    private String estadoCambiado;
    private OffsetDateTime fechaCambio;
    private String motivo;
}
