package ar.edu.utn.frba.dds.webclient.dto.autenticacion;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CuentaGoogleNuevaDTO {
  private String idToken;
  private String nombre;
  private String rol;
  private String tipoDonante;
}
