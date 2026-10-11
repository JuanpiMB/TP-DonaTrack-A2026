package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.util.List;
import lombok.Data;

@Data
public class ResultadoImportacionDTO {
  private int creados;
  private int actualizados;
  private List<String> errores;
}
