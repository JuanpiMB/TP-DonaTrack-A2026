package ar.edu.utn.frba.dds.common.eventos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DonacionRegistradaEventoDTO {
    private UUID donacionId;
    private UUID donanteId;
    private DestinatarioNotificacionDTO destinatario;
    private String handleBluesky;
    private Long fechaEpochMillis;
    private List<ItemDonadoDTO> items;
}
