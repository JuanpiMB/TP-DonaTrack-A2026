package ar.edu.utn.frba.dds.logistica.repositories;

import ar.edu.utn.frba.dds.logistica.domain.Ruta;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
@Data
public class RutaRepository {

	@NonNull
	private List<Ruta> rutas = new ArrayList<>();

	public List<Ruta> obtenerRutas() {
		return rutas;
	}

	public Ruta buscarRutaPorId(Long idRuta) {
		return rutas.stream()
				.filter(ruta -> ruta.getIdRuta().equals(idRuta))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"La ruta no fue encontrada"
				));
	}

	public Ruta guardarRuta(Ruta ruta) {
		rutas.add(ruta);
		return ruta;
	}

	public Ruta modificarRuta(Ruta datos) {
		Ruta ruta = buscarRutaPorId(datos.getIdRuta());

		ruta.setFecha(datos.getFecha());
		ruta.setEstadoRuta(datos.getEstadoRuta());
		ruta.setPosicionCamion(datos.getPosicionCamion());
		ruta.setDestinos(datos.getDestinos());
		ruta.setIdCamion(datos.getIdCamion());

		return ruta;
	}

	public Ruta eliminarRuta(Long idRuta) {
		Ruta ruta = buscarRutaPorId(idRuta);
		rutas.remove(ruta);
		return ruta;
	}

	public boolean existeRutaConId(Long idRuta) {
		return rutas.stream().anyMatch(ruta -> ruta.getIdRuta().equals(idRuta));
	}
}