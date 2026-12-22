package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RepresentanteNuevoDTO {
  private String nombre;
  private String genero;
  private String fechaNacimiento;
  private String direccion;
  private List<DocumentoDTO> documentos;
  private PerfilDeContactoDTO contacto;
}
