package ar.edu.utn.frba.dds.notificaciones.models.entities.notificacion;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.EstadoNotificacion;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;
import ar.edu.utn.frba.dds.notificaciones.strategies.MedioDeNotificacion;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Notificacion {
    private Destinatario destinatario;
    private String mensaje;
    private EstadoNotificacion estado;
    private TipoContacto medioElegido;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaEnvio;
    private String claveEvento;

    public Notificacion(Destinatario destinatario,String mensaje,TipoContacto medioElegido, String claveEvento) {
        this.destinatario = destinatario;
        this.mensaje = mensaje;
        this.medioElegido = medioElegido;
        this.claveEvento = claveEvento;
        this.estado = EstadoNotificacion.PENDIENTE;
        this.fechaCreacion = LocalDateTime.now();
    }


    public Boolean estaCompletada() {
        return this.estado == EstadoNotificacion.ENVIADA;
    }

    public void marcarComoEnviada() {
        this.estado = EstadoNotificacion.ENVIADA;
        this.fechaEnvio = LocalDateTime.now();
    }

    public void marcarComoFallida() {
        this.estado = EstadoNotificacion.FALLIDA;
    }
}