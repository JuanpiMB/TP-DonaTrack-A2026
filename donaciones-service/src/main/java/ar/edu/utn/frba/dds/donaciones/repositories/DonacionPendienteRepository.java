package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionPendiente;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonacionPendienteRepository extends JpaRepository<DonacionPendiente, UUID> {
	List<DonacionPendiente> findAllByOrderByFechaCargaAsc();
	List<DonacionPendiente> findByDonante_IdOrderByFechaCargaAsc(UUID idDonante);
}
