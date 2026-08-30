package ar.edu.utn.frba.dds.logistica.domain.camion;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
@Entity("camion")
public class Camion {
    String patente;
    Double capacidadVolumenM3;
    Double alturaM;
    Double capacidadCargaKG;
    Boolean activo;

    @Id
    Long idCamion; //

    public boolean estaDisponible(){
        return true;
    }
}
