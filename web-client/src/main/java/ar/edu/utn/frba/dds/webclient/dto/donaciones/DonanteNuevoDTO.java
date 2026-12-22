package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DonanteNuevoDTO {
  private String tipo;
  private String nombre;
  private String genero;
  private String fechaNacimiento;
  private String direccion;
  private String razonSocial;
  private String tipoOrganizacion;
  private String rubro;
  private List<Object> representantes;
  private PerfilDeContactoDTO contacto;
  private List<DocumentoDTO> documentos;
}
