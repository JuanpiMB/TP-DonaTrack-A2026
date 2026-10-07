package ar.edu.utn.frba.dds.logistica.repositories;

import static dev.morphia.query.experimental.filters.Filters.eq;

import ar.edu.utn.frba.dds.logistica.domain.entrega.Entrega;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoEntrega;
import dev.morphia.Datastore;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class EntregaRepository {

	private final Datastore datastore;

	public EntregaRepository(Datastore datastore) {
		this.datastore = datastore;
	}

	public List<Entrega> obtenerEntregas() {
		return datastore.find(Entrega.class).iterator().toList();
	}

	public Entrega buscarEntregaPorId(UUID idEntrega) {
		Entrega entrega = datastore.find(Entrega.class)
				.filter(eq("idEntrega", idEntrega))
				.first();

		if (entrega == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La entrega no fue encontrada");
		}

		return entrega;
	}

	public List<Entrega> buscarPorIdRuta(UUID idRuta) {
		return datastore.find(Entrega.class).filter(eq("idRuta", idRuta)).iterator().toList();
	}

	public List<Entrega> buscarPorEstado(EstadoEntrega estado) {
		return datastore.find(Entrega.class).filter(eq("estadoEntrega", estado)).iterator().toList();
	}

	public Entrega guardarEntrega(Entrega entrega) {
		if (entrega.getIdEntrega() == null) {
			entrega.setIdEntrega(UUID.randomUUID());
		}
		return datastore.save(entrega);
	}

	public Entrega modificarEntrega(Entrega datos) {
		buscarEntregaPorId(datos.getIdEntrega());
		return datastore.save(datos);
	}

	public Entrega eliminarEntrega(UUID idEntrega) {
		Entrega entrega = buscarEntregaPorId(idEntrega);
		datastore.delete(entrega);
		return entrega;
	}

	public boolean existeEntregaConId(UUID idEntrega) {
		return datastore.find(Entrega.class).filter(eq("idEntrega", idEntrega)).count() > 0;
	}
}