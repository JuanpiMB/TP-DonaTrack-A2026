package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.logistica.services.ports.fotos.AlmacenFotos;
import ar.edu.utn.frba.dds.logistica.services.ports.fotos.FotoNoGuardadaException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FotoService {

	private final AlmacenFotos almacenFotos;
	private final int maximoPorEntrega;
	private final Set<String> tiposPermitidos;

	public FotoService(
			AlmacenFotos almacenFotos,
			@Value("${logistica.fotos.maximo-por-entrega}") int maximoPorEntrega,
			@Value("${logistica.fotos.tipos-permitidos}") List<String> tiposPermitidos
	) {
		this.almacenFotos = almacenFotos;
		this.maximoPorEntrega = maximoPorEntrega;
		this.tiposPermitidos = tiposPermitidos.stream()
				.map(tipo -> tipo.trim().toLowerCase(Locale.ROOT))
				.collect(Collectors.toSet());
	}

	public List<String> guardarFotosDeRecepcion(List<FotoSubida> fotos) {
		if (fotos == null || fotos.isEmpty()) {
			return List.of();
		}
		validar(fotos);
		return fotos.stream().map(this::guardar).toList();
	}

	private String guardar(FotoSubida foto) {
		try {
			return almacenFotos.guardar(foto.contenido());
		} catch (FotoNoGuardadaException e) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
					"No se pudo guardar la foto " + foto.nombreArchivo(), e);
		}
	}

	private void validar(List<FotoSubida> fotos) {
		if (fotos.size() > maximoPorEntrega) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Se pueden cargar como máximo " + maximoPorEntrega + " fotos por entrega");
		}
		for (FotoSubida foto : fotos) {
			if (foto.contenido() == null || foto.contenido().length == 0) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"La foto " + foto.nombreArchivo() + " está vacía");
			}
			String tipo = foto.tipoContenido() == null
					? "" : foto.tipoContenido().toLowerCase(Locale.ROOT);
			if (!tiposPermitidos.contains(tipo)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"La foto " + foto.nombreArchivo() + " no es una imagen permitida");
			}
		}
	}
}
