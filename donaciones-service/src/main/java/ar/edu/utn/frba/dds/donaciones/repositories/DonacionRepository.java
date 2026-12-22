package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonacionRepository extends JpaRepository<Donacion, UUID> {
	List<Donacion> findByDonanteAsociado_IdOrderByFechaDonacionDesc(UUID idDonante);
}
