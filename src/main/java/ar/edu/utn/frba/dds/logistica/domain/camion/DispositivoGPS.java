package ar.edu.utn.frba.dds.logistica.domain.camion;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor

public class DispositivoGPS {
    Long idDispositivo;
    Long idCamion;
    private Double latitud;
    private Double longitud;
    private Double velocidadKmh;
    private LocalDateTime timestamp;
    private boolean senialActiva;

    public void actualizarPosicion(Double latitud, Double longitud, Double velocidadKmh, LocalDateTime timestamp) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.velocidadKmh = velocidadKmh;
        this.timestamp = timestamp;
        this.senialActiva = true;
    }

    public void marcarSenialPerdida() {
        this.senialActiva = false;
    }

    public boolean tienePosicionRegistrada() {
        return this.timestamp != null;
    }

    public boolean estaAsociadoACamion(){
        return this.idCamion != null;
    }
}