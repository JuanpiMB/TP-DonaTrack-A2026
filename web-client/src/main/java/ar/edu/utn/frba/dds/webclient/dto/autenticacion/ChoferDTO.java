package ar.edu.utn.frba.dds.webclient.dto.autenticacion;

import java.util.UUID;
import lombok.Data;

@Data
public class ChoferDTO {
  private UUID idCuenta;
  private String correo;
  private String nombre;
  private UUID idCamion;
}
