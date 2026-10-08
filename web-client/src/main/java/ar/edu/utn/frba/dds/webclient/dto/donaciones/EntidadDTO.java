package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;
import lombok.Data;

@Data
public class EntidadDTO {
  @JsonProperty("id_entidad_beneficiaria")
  private UUID id;
  private String razonSocial;
  private String direccion; 
}
