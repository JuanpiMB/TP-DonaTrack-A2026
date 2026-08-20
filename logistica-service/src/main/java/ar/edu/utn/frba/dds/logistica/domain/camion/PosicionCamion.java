package ar.edu.utn.frba.dds.logistica.domain.camion;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "posicion_camion")
public class PosicionCamion {
    private Double latitud;
    private Double longitud;
    private Double velocidadKmh;
    private LocalDateTime timestamp;
}