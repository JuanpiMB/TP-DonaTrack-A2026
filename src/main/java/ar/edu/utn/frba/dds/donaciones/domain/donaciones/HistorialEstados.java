package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.EstadoDonacion;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Date;

@Data
@RequiredArgsConstructor
public class HistorialEstados {
    private final EstadoDonacion estadoAnterior;
    private final EstadoDonacion estadoCambiado;
    private final Date fechaCambio;
    private final String idUsuarioQueLoCambio;
    private String motivo;
}
