package ar.edu.utn.frba.dds.logistica.domain.camion;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Indexed;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity("posicion_camion")
public class PosicionCamion {
    @Id
    private ObjectId id;
    @Indexed
    private UUID idRuta;

    private Double latitud;
    private Double longitud;
    private Double velocidadKmh;
    private LocalDateTime timestamp;

    public PosicionCamion(Double latitud, Double longitud, Double velocidadKmh, LocalDateTime timestamp) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.velocidadKmh = velocidadKmh;
        this.timestamp = timestamp;
    }
}