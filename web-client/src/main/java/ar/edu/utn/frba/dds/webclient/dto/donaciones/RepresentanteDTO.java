package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class RepresentanteDTO {
  @JsonProperty("id_representante")
  private UUID id;
  private String nombre;
  private String genero;
  private Date fechaDeNacimiento;
  private String direccion;
  private List<DocumentoDTO> documentos;
  private PerfilDeContactoDTO medioContacto;
}
