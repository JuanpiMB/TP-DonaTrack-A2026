package ar.edu.utn.frba.dds.logistica.repositories;

import static dev.morphia.query.experimental.filters.Filters.eq;

import ar.edu.utn.frba.dds.logistica.domain.Ruta;
import dev.morphia.Datastore;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Data;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
@Data
public class RutaRepository {

	private final Datastore datastore;

	public RutaRepository(Datastore datastore) {
		this.datastore = datastore;
	}

	public List<Ruta> obtenerRutas() {
		return datastore.find(Ruta.class).iterator().toList();
	}

	public Ruta buscarRutaPorId(UUID idRuta) {
		Ruta ruta = datastore.find(Ruta.class)
				.filter(eq("idRuta", idRuta))
				.first();

		if (ruta == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La ruta no fue encontrada");
		}

		return ruta;
	}

	public Ruta guardarRuta(Ruta ruta) {
		if (ruta.getIdRuta() == null) {
			ruta.setIdRuta(UUID.randomUUID());
		}
		return datastore.save(ruta);
	}

	public Ruta modificarRuta(Ruta datos) {
		buscarRutaPorId(datos.getIdRuta());
		return datastore.save(datos);
	}

	public Ruta eliminarRuta(UUID idRuta) {
		Ruta ruta = buscarRutaPorId(idRuta);
		datastore.delete(ruta);
		return ruta;
	}

	public boolean existeRutaConId(UUID idRuta) {
		return datastore.find(Ruta.class).filter(eq("idRuta", idRuta)).count() > 0;
	}
}