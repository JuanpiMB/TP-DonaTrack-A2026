package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
public class DonacionDTO {
    private UUID idDonacion;
    private DonanteDTO donanteAsociado;
    private List<DonacionResultanteDTO> donacionesResultantes;
    private LocalDate fechaDonacion;
}
