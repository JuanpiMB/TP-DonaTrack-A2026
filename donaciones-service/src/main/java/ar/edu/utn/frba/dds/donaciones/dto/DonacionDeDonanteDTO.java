package ar.edu.utn.frba.dds.donaciones.dto;

import java.time.LocalDate;
import java.util.UUID;

public record DonacionDeDonanteDTO(
	UUID idResultante,
	String categoria,
	String subcategoria,
	String descripcion,
	Integer cantidad,
	String unidad,
	Boolean esUsado,
	String estado,
	UUID idEntidad,
	String entidad,
	LocalDate fechaDonacion
){}

