package ar.edu.utn.frba.dds.donaciones.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DonacionPendienteDTO(
	UUID id,
	UUID idDonante,
	String donante,
	String descripcionGeneral,
	LocalDate fechaCarga,
	List<BienPendienteDTO> bienes
){
	public record BienPendienteDTO(
		String descripcion,
		String categoria,
		String subcategoria,
		Integer cantidad,
		String unidad,
		Boolean esUsado,
		LocalDate fechaDeVencimiento,
		String foto
	){}
}
