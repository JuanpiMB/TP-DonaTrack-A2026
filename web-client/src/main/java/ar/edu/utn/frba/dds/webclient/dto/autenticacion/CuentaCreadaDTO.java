package ar.edu.utn.frba.dds.webclient.dto.autenticacion;

import java.util.UUID;
import lombok.Data;

@Data
public class CuentaCreadaDTO {
  private UUID idCuenta;
  private String claveTemporal;
}
