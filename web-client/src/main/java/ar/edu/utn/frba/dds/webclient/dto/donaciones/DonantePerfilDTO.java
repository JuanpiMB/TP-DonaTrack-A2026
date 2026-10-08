package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class DonantePerfilDTO {
	private UUID id;
	private String tipo;
	private String nombre;
	private String genero;
	private String direccion;
	private String razonSocial;
	private String tipoOrganizacion;
	private String rubro;
	private Date fechaDeNacimiento;
	private List<DocumentoDTO> documentos;
	private PerfilDeContactoDTO perfilDeContacto;
	private LocalDate fechaAlta;
	private LocalDate ultimaDonacion;
}
