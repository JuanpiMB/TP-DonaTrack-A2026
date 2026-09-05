package ar.edu.utn.frba.dds.logistica.repositories;


import static dev.morphia.query.experimental.filters.Filters.eq;

import ar.edu.utn.frba.dds.logistica.domain.camion.PosicionCamion;
import dev.morphia.Datastore;
import dev.morphia.query.FindOptions;
import dev.morphia.query.Sort;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class PosicionCamionRepository {
	private final Datastore datastore;

	public PosicionCamionRepository(Datastore datastore) {
		this.datastore = datastore;
	}

	public PosicionCamion guardar(PosicionCamion posicion) {
		return this.datastore.save(posicion);
	}

	public List<PosicionCamion> buscarPorIdRuta(UUID idRuta) {
		return datastore.find(PosicionCamion.class)
				.filter(eq("idRuta", idRuta))
				.iterator(new FindOptions().sort(Sort.descending("timestamp")))
				.toList();
	}

	public PosicionCamion ultimaPosicion(UUID idRuta) {
		return datastore.find(PosicionCamion.class)
				.filter(eq("idRuta", idRuta))
				.first(new FindOptions().sort(Sort.descending("timestamp")));
	}
}
