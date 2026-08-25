package ar.edu.utn.frba.dds.logistica.domain.camion;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@AllArgsConstructor
@Document(collection = "camion")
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
