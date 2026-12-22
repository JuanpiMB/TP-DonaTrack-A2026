package ar.edu.utn.frba.dds.webclient.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EntidadEnMapaDTO {
  private EntregaRecibidaDTO.Entidad entidad;
  private List<EntregaRecibidaDTO> entregas;
}
