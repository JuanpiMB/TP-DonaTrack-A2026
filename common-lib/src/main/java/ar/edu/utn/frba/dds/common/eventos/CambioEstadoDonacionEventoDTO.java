package ar.edu.utn.frba.dds.common.eventos;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CambioEstadoDonacionEventoDTO {

  private UUID idDonacionResultante;

  private String nuevoEstado;

  private String motivo;
}
