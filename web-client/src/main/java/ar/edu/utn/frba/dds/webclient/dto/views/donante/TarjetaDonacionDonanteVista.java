package ar.edu.utn.frba.dds.webclient.dto.views.donante;

import java.util.UUID;
import lombok.Data;

// Aca voy a poner lo que necesita el HTML para mostrar
@Data
public class TarjetaDonacionDonanteVista {
	private UUID idResultante;
	private String categoria; // por ejemplo son fideos, esto seria "Alimentos"
	private String titulo; // Aca si estaria el "Fideos"
	private String cantidad;
	private String entidad; // si no tiene ninguna asignada seria NULL
	private String fecha; //08/10/2026
	private String fechaIso; // 2026-08-10 esto es lo que necesita el <time datetime>
	private String estadoTexto;
	private String estadoClase;
}


