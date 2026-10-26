package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.util.UUID;
import lombok.Data;

@Data
public class DonanteResumenDTO {
  private UUID id;
  private String tipo;
  private String nombre;
  private String razonSocial;
  private DocumentoDTO documento;
}
