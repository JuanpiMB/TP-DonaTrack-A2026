package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CategoriaRepository extends JpaRepository<Categoria, UUID> {
    Optional<Categoria> findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}
