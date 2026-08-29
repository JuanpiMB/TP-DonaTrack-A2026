package ar.edu.utn.frba.dds.logistica.domain.entrega;

import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Indexed;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity("entrega")
public class Entrega {
    @Id
    private Long idEntrega;
    @Indexed
    private EstadoEntrega estadoEntrega;
    private String direccionEntrega;
    private LocalDateTime fechaEntrega;
    private String justificacion;
    private List<String> fotos;
    private Integer orden;
    private List<Long> idsDonacionesResultantes;
    private Long idCamion;
    @Indexed
    private Long idRuta;
    private Long idEntidadBeneficiaria;
    private List<HistorialEstadoEntrega> historial;

    public void confirmarRecepcion(List<String> fotos) {
        this.estadoEntrega = EstadoEntrega.RECIBIDA;
        this.fotos = fotos;
        agregarCambioAlHistorial(EstadoEntrega.RECIBIDA);
    }

    public void confimarRecepcion(List<String> fotos) {
        this.confirmarRecepcion(fotos);
    }

    public void marcarNoRecibida(String justificacion) {
        this.estadoEntrega = EstadoEntrega.NO_RECIBIDA;
        this.justificacion = justificacion;
        agregarCambioAlHistorial(EstadoEntrega.NO_RECIBIDA);
    }

    public void marcarNoRecibidad(String justificacion) {
        this.marcarNoRecibida(justificacion);
    }

    public void volverAPendiente() {
        this.estadoEntrega = EstadoEntrega.PENDIENTE;
        agregarCambioAlHistorial(EstadoEntrega.PENDIENTE);
    }

    public void iniciarTraslado() {
        this.estadoEntrega = EstadoEntrega.EN_TRASLADO;
        agregarCambioAlHistorial(EstadoEntrega.EN_TRASLADO);
    }

    private void agregarCambioAlHistorial(EstadoEntrega nuevoEstado) {
        if (this.historial == null) {
            this.historial = new ArrayList<>();
        }

        this.historial.add(new HistorialEstadoEntrega(nuevoEstado, LocalDateTime.now()));
    }
}