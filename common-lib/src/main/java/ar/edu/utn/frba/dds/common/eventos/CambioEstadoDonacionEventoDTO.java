package ar.edu.utn.frba.dds.common.eventos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CambioEstadoDonacionEventoDTO {

  private Long idDonacionResultante;

  private String nuevoEstado;

  private String motivo;
}
