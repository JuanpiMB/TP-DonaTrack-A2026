package ar.edu.utn.frba.dds.webclient.services.api;

import ar.edu.utn.frba.dds.webclient.dto.incentivos.CategoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.InsigniaDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.MetricaDonanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.MisionCumplidaDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.ProgresoMisionDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.RankingMensualDTO;
import ar.edu.utn.frba.dds.webclient.services.internal.WebApiCallerService;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class IncentivosApiService {
	private final WebApiCallerService webApiCallerService;
	private final String incentivoServiceUrl;

	public IncentivosApiService(WebApiCallerService webApiCallerService,
	                            @Value("${incentivos.service.url}") String incentivoServiceUrl) {
		this.webApiCallerService = webApiCallerService;
		this.incentivoServiceUrl = incentivoServiceUrl;
	}

	public List<InsigniaDTO> obtenerInsignias(UUID donanteId) {
		return webApiCallerService.getList(urlDonante(donanteId) + "/insignias", InsigniaDTO.class);
	}

	public List<MisionCumplidaDTO> obtenerMisionesCompletadas(UUID donanteId) {
		return webApiCallerService.getList(urlDonante(donanteId) + "/misiones-completadas", MisionCumplidaDTO.class);
	}

	public Optional<ProgresoMisionDTO> obtenerMisionActiva(UUID donanteId) {
		return webApiCallerService.getOpcional(urlDonante(donanteId) + "/mision-activa", ProgresoMisionDTO.class);
	}

	public Optional<CategoriaDTO> obtenerCategoria(UUID donanteId) {
		return webApiCallerService.getOpcional(urlDonante(donanteId) + "/categoria", CategoriaDTO.class);
	}

	public Optional<MetricaDonanteDTO> obtenerMetricas(UUID donanteId) {
		return webApiCallerService.getOpcional(urlDonante(donanteId) + "/metricas", MetricaDonanteDTO.class);
	}

	public InsigniaDTO configurarVisiblidad(UUID donanteId, String insigniaId, boolean esVisible) {
		return webApiCallerService.patch(
				urlDonante(donanteId) + "/insignias/" + insigniaId,
				Map.of("esVisible", esVisible),
				InsigniaDTO.class);
	}

	public List<RankingMensualDTO> obtenerHistorialDeRankings(){
		return webApiCallerService.getList(urlRankings(), RankingMensualDTO.class);
	}

	public Optional<RankingMensualDTO> obtenerUltimoRanking() {
		return webApiCallerService.getOpcional(urlRankings() + "/ultimo", RankingMensualDTO.class);
	}

	public RankingMensualDTO generarRanking(int anio, int mes){
		return webApiCallerService.post(
				urlRankings() + "/" + anio + "/" + mes,
				Map.of(),
				RankingMensualDTO.class);
	}

	private String urlDonante(UUID donanteId) {
		return incentivoServiceUrl + "/incentivos/donantes/" + donanteId;
	}

	private String urlRankings() {
		return incentivoServiceUrl + "/incentivos/rankings";
	}
}
