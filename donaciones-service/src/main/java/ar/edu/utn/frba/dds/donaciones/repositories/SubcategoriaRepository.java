package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Categoria;
import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SubcategoriaRepository extends JpaRepository<Subcategoria, UUID> {
}