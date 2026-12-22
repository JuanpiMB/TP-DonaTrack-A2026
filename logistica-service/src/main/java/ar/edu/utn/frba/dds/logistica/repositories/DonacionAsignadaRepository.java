package ar.edu.utn.frba.dds.logistica.repositories;

import static dev.morphia.query.experimental.filters.Filters.eq;
import static dev.morphia.query.experimental.filters.Filters.in;

import ar.edu.utn.frba.dds.logistica.domain.donacion.DonacionAsignadaLogistica;
import ar.edu.utn.frba.dds.logistica.domain.enums.EstadoPlanificacionDonacion;
import dev.morphia.Datastore;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class DonacionAsignadaRepository {

	private final Datastore datastore;

	public DonacionAsignadaRepository(Datastore datastore) {
		this.datastore = datastore;
	}

	public DonacionAsignadaLogistica guardar(DonacionAsignadaLogistica donacion) {
		return datastore.save(donacion);
	}

	public Optional<DonacionAsignadaLogistica> buscarPorId(UUID idDonacionResultante) {
		return Optional.ofNullable(datastore.find(DonacionAsignadaLogistica.class)
				.filter(eq("idDonacionResultante", idDonacionResultante))
				.first());
	}

	public boolean existe(UUID idDonacionResultante) {
		return datastore.find(DonacionAsignadaLogistica.class)
				.filter(eq("idDonacionResultante", idDonacionResultante))
				.count() > 0;
	}

	public List<DonacionAsignadaLogistica> buscarPorIds(List<UUID> idsDonacionesResultantes) {
		return datastore.find(DonacionAsignadaLogistica.class)
				.filter(in("idDonacionResultante", idsDonacionesResultantes))
				.iterator()
				.toList();
	}

	public List<DonacionAsignadaLogistica> buscarPorDonante(UUID donanteId) {
		return datastore.find(DonacionAsignadaLogistica.class)
				.filter(eq("donanteId", donanteId))
				.iterator()
				.toList();
	}

	// Las que todavía no se mandaron a planificar (o volvieron a pendiente tras un callback fallido)
	public List<DonacionAsignadaLogistica> buscarPendientes() {
		return datastore.find(DonacionAsignadaLogistica.class)
				.filter(eq("estado", EstadoPlanificacionDonacion.PENDIENTE))
				.iterator()
				.toList();
	}
}
