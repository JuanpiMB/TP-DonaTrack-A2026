package ar.edu.utn.frba.dds.webclient.services;
import ar.edu.utn.frba.dds.webclient.dto.NecesidadDTO;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DonacionesApiService{
	private final WebApiCallerService webApiCallerService;
	private final String donacionesServiceUrl;

	public DonacionesApiService(WebApiCallerService webApiCallerService,
															@Value("${donaciones.url}") String donacionesServiceUrl) {
		this.webApiCallerService = webApiCallerService;
		this.donacionesServiceUrl = donacionesServiceUrl;
	}

	public List<NecesidadDTO> obtenerNecesidades(UUID idEntidad){
		return webApiCallerService.getList(urlNecesidades(idEntidad), NecesidadDTO.class);
	}

	public NecesidadDTO crearNecesidad(UUID idEntidad, NecesidadDTO necesidad){
		return webApiCallerService.post(urlNecesidades(idEntidad), necesidad, NecesidadDTO.class);
	}

	public NecesidadDTO modificarNecesidad(UUID idEntidad,UUID idNecesidad, NecesidadDTO necesidad){
		return webApiCallerService.patch(
				urlNecesidades(idEntidad) + "/" + idNecesidad, necesidad, NecesidadDTO.class);
	}

	public void eliminarNecesidad(UUID idEntidad, UUID idNecesidad){
		webApiCallerService.delete(urlNecesidades(idEntidad) + "/" + idNecesidad);
	}

	private String urlNecesidades(UUID idEntidad) {
		return donacionesServiceUrl + "/entidades/" + idEntidad + "/necesidades";
	}
}
