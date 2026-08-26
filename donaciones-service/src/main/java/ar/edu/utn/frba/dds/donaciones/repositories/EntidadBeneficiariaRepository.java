package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntidadBeneficiariaRepository
        extends JpaRepository<EntidadBeneficiaria, UUID> {
}
