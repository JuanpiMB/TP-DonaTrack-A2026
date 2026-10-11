package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.incentivos.InsigniaDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.MetricaDonanteDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.MisionCumplidaDTO;
import ar.edu.utn.frba.dds.webclient.dto.incentivos.ProgresoMisionDTO;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ar.edu.utn.frba.dds.webclient.services.api.IncentivosApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IncentivoService {

	private final IncentivosApiService incentivosApiService;

	public List<InsigniaDTO> insignias(UUID donanteId) {
		return incentivosApiService.obtenerInsignias(donanteId);
	}

	public Optional<ProgresoMisionDTO> misionActiva(UUID donanteId) {
		return incentivosApiService.obtenerMisionActiva(donanteId);
	}

	public List<MisionCumplidaDTO> misionesCompletadas(UUID donanteId) {
		return incentivosApiService.obtenerMisionesCompletadas(donanteId);
	}

	public MetricaDonanteDTO metricas(UUID donanteId) {
		return incentivosApiService.obtenerMetricas(donanteId);
	}
}