package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class DonanteDTO {
  private UUID id;
  private String nombre;       // donante humano
  private String razonSocial;  // donante jurídico
  private List<DocumentoDTO> documentos;
}
