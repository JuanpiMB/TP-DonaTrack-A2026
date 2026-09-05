package ar.edu.utn.frba.dds.notificaciones.domain.notificacion;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.notificaciones.domain.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.domain.enums.EstadoNotificacion;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "notificacion")
@Getter @Setter
@NoArgsConstructor
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idNotificacion;

    @Column(name = "destinatario_nombre")
    private String destinatarioNombre;

    @Column(name = "destinatario_contacto")
    private String destinatarioContacto;


    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_destinatario", referencedColumnName = "id_destinatario")
    private Destinatario destinatario;

    @Column(nullable = false,columnDefinition = "TEXT")
    private String mensaje;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoNotificacion estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "medio_elegido", nullable = false)
    private TipoContacto medioElegido;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_envio")
    private LocalDateTime fechaEnvio;

    @Column(name = "clave_evento")
    private String claveEvento;

    @Column(name = "motivo_fallo")
    private String motivoFallo;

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