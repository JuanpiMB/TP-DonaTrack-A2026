package ar.edu.utn.frba.dds.webclient.dto.views.donante;

import java.util.UUID;
import lombok.Data;

@Data
public class DetalleDonacionVista {

	// Encabezado
	private UUID idResultante;
	private String titulo;
	private String estadoTexto;
	private String estadoClase;
	private String fecha;
	private String fechaIso;

	// Bienes de la donacion
	private String descripcion;
	private String categoria;
	private String subcategoria;
	private String cantidad;
	private String estadoBienes;

	private boolean entregada;
	private boolean enCamino;
	private RecorridoDonacionVista recorrido;
}
