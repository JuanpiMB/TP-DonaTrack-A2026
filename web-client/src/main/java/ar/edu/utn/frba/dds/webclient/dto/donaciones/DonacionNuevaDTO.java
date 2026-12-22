package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DonacionNuevaDTO {
    private UUID donanteId;
    private String descripcionGeneral;
    private List<BienADonarDTO> items;
}
