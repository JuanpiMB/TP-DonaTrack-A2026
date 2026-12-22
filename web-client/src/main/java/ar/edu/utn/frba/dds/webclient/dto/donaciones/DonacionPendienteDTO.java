package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class DonacionPendienteDTO {
	private UUID id;
	private UUID idDonante;
	private String donante;
	private String descripcionGeneral;
	private LocalDate fechaCarga;
	private List<BienPendienteDTO> bienes;
}
