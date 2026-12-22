package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Categoria;
import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.exceptions.SolicitudInvalidaException;
import ar.edu.utn.frba.dds.donaciones.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.requests.SubcategoriaRequest;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubcategoriaService {

    private final SubcategoriaRepository subcategoriaRepository;
    private final CategoriaRepository categoriaRepository;

    public List<Subcategoria> obtenerPorCategoria(UUID idCategoria) {
        Categoria categoria = categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada con ID: " + idCategoria));

        return categoria.getSubcategorias();
    }

    public Subcategoria obtenerPorId(UUID idSubcategoria) {
        return subcategoriaRepository.findById(idSubcategoria)
                .orElseThrow(() -> new EntityNotFoundException("Subcategoría no encontrada con ID: " + idSubcategoria));
    }

    public Subcategoria resolverReferencia(Subcategoria referencia, String campo) {
        if (referencia == null) {
            throw new SolicitudInvalidaException(Map.of(campo, "La subcategoría es obligatoria"));
        }
        Subcategoria persistida;
        if (referencia.getId_subcategoria() != null) {
            persistida = subcategoriaRepository.findById(referencia.getId_subcategoria())
                    .orElseThrow(() -> new SolicitudInvalidaException(
                            Map.of(campo, "La subcategoría indicada no existe")));
            if (referencia.getNombre() != null && !referencia.getNombre().isBlank()
                    && !persistida.getNombre().equals(referencia.getNombre().trim())) {
                throw new SolicitudInvalidaException(
                        Map.of(campo, "El nombre y el identificador de subcategoría no coinciden"));
            }
        } else {
            if (referencia.getNombre() == null || referencia.getNombre().isBlank()) {
                throw new SolicitudInvalidaException(
                        Map.of(campo, "La subcategoría debe indicar un identificador o nombre"));
            }
            persistida = subcategoriaRepository.findByNombre(referencia.getNombre().trim())
                    .orElseThrow(() -> new SolicitudInvalidaException(
                            Map.of(campo, "La subcategoría indicada no existe")));
        }
        return persistida;
    }

    public Subcategoria crear(UUID idCategoria, SubcategoriaRequest request) {
        Categoria categoria = categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada con ID: " + idCategoria));

        if (subcategoriaRepository.existsByNombre(request.nombre())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una subcategoría con el nombre '" + request.nombre() + "'"
            );
        }

        Subcategoria nuevaSubcategoria = new Subcategoria(request.nombre(), categoria);
        return subcategoriaRepository.save(nuevaSubcategoria);
    }

    public Subcategoria actualizar(UUID idSubcategoria, SubcategoriaRequest request) {
        Subcategoria existente = this.obtenerPorId(idSubcategoria);

        validarNombreDisponible(request.nombre(), idSubcategoria);

        existente.setNombre(request.nombre());
        return subcategoriaRepository.save(existente);
    }

    private void validarNombreDisponible(String nombre, UUID idActual) {
        subcategoriaRepository.findByNombre(nombre)
                .filter(otra -> !otra.getId_subcategoria().equals(idActual))
                .ifPresent(otra -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Ya existe otra subcategoría con el nombre '" + nombre + "'"
                    );
                });
    }

    @Transactional
    public void eliminar(UUID idSubcategoria) {
        Subcategoria subcategoria = subcategoriaRepository.findById(idSubcategoria)
                .orElseThrow(() -> new EntityNotFoundException("Subcategoría no encontrada."));
        Categoria categoria = subcategoria.getCategoria();
        categoria.getSubcategorias().remove(subcategoria);
        subcategoriaRepository.delete(subcategoria);
    }
}
