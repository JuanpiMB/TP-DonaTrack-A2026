package ar.edu.utn.frba.dds.logistica.domain.camion;

import lombok.Data;
import lombok.NonNull;

import java.time.LocalDateTime;

@Data
public class PosicionCamion {
    @NonNull Double latitud;
    @NonNull Double longitud;
    LocalDateTime timestamp;
}
