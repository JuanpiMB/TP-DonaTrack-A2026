package ar.edu.utn.frba.dds.notificaciones.models.entities.notificaciones;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.EstadoNotificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.TipoEventoNotificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.medios.MedioDeNotificacion;
import lombok.Data;

@Data
public class Notificacion {
    private Destinatario destinatario;
    private String mensaje;
    private EstadoNotificacion estado;
    private MedioDeNotificacion medioElegido;
    private TipoEventoNotificacion tipoEvento;

    public Notificacion(
            Destinatario destinatario,
            String mensaje,
            MedioDeNotificacion medioElegido,
            TipoEventoNotificacion tipoEvento
    ) {
        this.destinatario = destinatario;
        this.mensaje = mensaje;
        this.medioElegido = medioElegido;
        this.tipoEvento = tipoEvento;
        this.estado = EstadoNotificacion.PENDIENTE;
    }

    public Boolean estaCompletada() {
        return this.estado == EstadoNotificacion.ENVIADA;
    }

    public void marcarComoEnviada() {
        this.estado = EstadoNotificacion.ENVIADA;
    }

    public void marcarComoFallida() {
        this.estado = EstadoNotificacion.FALLIDA;
    }
}