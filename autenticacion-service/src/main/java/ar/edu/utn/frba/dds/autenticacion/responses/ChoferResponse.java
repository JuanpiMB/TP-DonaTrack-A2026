package ar.edu.utn.frba.dds.autenticacion.responses;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChoferResponse {

  private UUID idCuenta;
  private String correo;
  private String nombre;
  private UUID idCamion;
}
