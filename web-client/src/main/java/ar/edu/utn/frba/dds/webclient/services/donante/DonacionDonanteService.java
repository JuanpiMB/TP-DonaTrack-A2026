package ar.edu.utn.frba.dds.webclient.services.donante;


import ar.edu.utn.frba.dds.webclient.dto.donaciones.DonacionDonanteDTO;
import ar.edu.utn.frba.dds.webclient.services.DonacionesApiService;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DonacionDonanteService {
	private static final String PREFIJO_CATEGORIA = "categoria:";
	private static final String PREFIJO_SUBCATEGORIA = "subcategoria:";

	private static final Set<String> ESTADO_EN_CURSO =
			Set.of("ASIGNACION_REALIZADA", "LISTA_PARA_ENTREGAR", "EN_TRASLADO");

	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter FORMATO_MES =
				DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale.forLanguageTag("es-AR"));

	private static final DonacionesApiService donacionesApiService;

	//-----------------------LO QUE TIENE QUE TRAER-----------------------

	public List<DonacionDonanteDTO> donacionesDe(UUID idDonante){
		return donacionesApiService.obtenerDonacionesDeDonante(idDonante);
	}

	public
}

