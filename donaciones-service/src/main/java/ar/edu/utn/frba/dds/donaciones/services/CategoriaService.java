package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Categoria;
import ar.edu.utn.frba.dds.donaciones.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.requests.CategoriaRequest;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<Categoria> obtenerTodas() {
        return categoriaRepository.findAll();
    }

    public Categoria crear(CategoriaRequest request) {
        Categoria categoriaCreada = new Categoria(request.nombre());
        return categoriaRepository.save(categoriaCreada);
    }

    public Categoria actualizar(UUID id, CategoriaRequest categoriaActualizada) {
        Categoria existente = categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada"));

        existente.setNombre(categoriaActualizada.nombre());
        return categoriaRepository.save(existente);
    }

    public void eliminar(UUID id) {
        categoriaRepository.deleteById(id);
    }
}