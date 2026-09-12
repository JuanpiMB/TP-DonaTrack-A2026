package ar.edu.utn.frba.dds.logistica.domain.camion;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity("camion")
public class Camion {
    String patente;
    Double capacidadVolumenM3;
    Double alturaM;
    Double capacidadCargaKG;
    Boolean activo;

    @Id
    UUID idCamion;

    public boolean estaDisponible(){
        return Boolean.TRUE.equals(this.activo);
    }
}
