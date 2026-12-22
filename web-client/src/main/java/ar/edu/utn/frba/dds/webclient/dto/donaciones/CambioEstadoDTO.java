package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import lombok.AllArgsConstructor;
import lombok.Data;

// Cuerpo de PATCH /donaciones/resultantes/{id}/estado. El backend rechaza campos de más.
@Data
@AllArgsConstructor
public class CambioEstadoDTO {
    private String estado;
    private String motivo;
}
