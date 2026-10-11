package ar.edu.utn.frba.dds.autenticacion.responses;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuentaCreadaResponse {

  private UUID idCuenta;
  private String claveTemporal;
}
