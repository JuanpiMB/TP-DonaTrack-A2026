package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoImportacion;
import ar.edu.utn.frba.dds.donaciones.domain.importacion.ImportacionDonantes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ImportacionDonantesRepository extends JpaRepository<ImportacionDonantes, UUID> {

    Optional<ImportacionDonantes> findFirstByOrderByInicioDesc();

    boolean existsByEstado(EstadoImportacion estado);

    List<ImportacionDonantes> findByEstado(EstadoImportacion estado);
}
