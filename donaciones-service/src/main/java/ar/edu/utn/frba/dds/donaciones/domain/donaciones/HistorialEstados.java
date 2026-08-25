package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Embeddable
@Setter
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HistorialEstados {
    @Enumerated(EnumType.STRING)
    private EstadoDonacion estadoAnterior;

    @Enumerated(EnumType.STRING)
    private EstadoDonacion estadoCambiado;

    @Column
    private Date fechaCambio;

    @Column
    private UUID idUsuarioQueLoCambio;

    @Column
    private String motivo;

    public HistorialEstados(EstadoDonacion estadoAnterior, EstadoDonacion estadoCambiado, Date fechaCambio, UUID idUsuario, String motivo){
        this.estadoAnterior = estadoAnterior;
        this.estadoCambiado = estadoCambiado;
        this.fechaCambio = fechaCambio;
        this.idUsuarioQueLoCambio = idUsuario;
        this.motivo = motivo;
    }
}
