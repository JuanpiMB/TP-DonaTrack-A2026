package ar.edu.utn.frba.dds.webclient.dto.incentivos;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Data;

@Data
public class MisionCumplidaDTO {
	private UUID misionId;
	private String titulo;
	private String descripcion;
	private LocalDateTime fechaCumplimiento;
}
