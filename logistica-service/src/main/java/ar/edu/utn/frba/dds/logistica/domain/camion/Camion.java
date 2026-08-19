package ar.edu.utn.frba.dds.logistica.domain.camion;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Camion {
    String patente;
    Double capacidadVolumenM3;
    Double alturaM;
    Double capacidadCargaKG;
    Boolean activo;
    Long idCamion;

    public boolean estaDisponible(){
        return true;
    }
}
