package ar.edu.utn.frba.dds.donaciones.controllers;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Categoria;
import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.requests.CategoriaRequest;
import ar.edu.utn.frba.dds.donaciones.requests.SubcategoriaRequest;
import ar.edu.utn.frba.dds.donaciones.services.CategoriaService;
import ar.edu.utn.frba.dds.donaciones.services.SubcategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/categorias")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final SubcategoriaService subcategoriaService;

    // ==========================================
    // ENDPOINTS DE CATEGORÍAS
    // ==========================================

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE', 'ENTIDAD')")
    public ResponseEntity<?> obtenerCategorias() {
        List<Categoria> categorias = categoriaService.obtenerTodas();
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", categorias
        ));
    }

    @PostMapping
    public ResponseEntity<?> crearCategoria(@RequestBody CategoriaRequest request) {
        Categoria categoria = categoriaService.crear(request);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", categoria
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarCategoria(@PathVariable UUID id, @RequestBody CategoriaRequest request) {
        Categoria categoria = categoriaService.actualizar(id, request);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", categoria
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable UUID id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // ENDPOINTS DE SUBCATEGORÍAS ANIDADAS
    // ==========================================

    @GetMapping("/{idCategoria}/subcategorias")
    @PreAuthorize("hasAnyRole('ADMIN', 'DONANTE', 'ENTIDAD')")
    public ResponseEntity<?> obtenerSubcategorias(@PathVariable UUID idCategoria) {
        List<Subcategoria> subcategorias = subcategoriaService.obtenerPorCategoria(idCategoria);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", subcategorias
        ));
    }

    @PostMapping("/{idCategoria}/subcategorias")
    public ResponseEntity<?> crearSubcategoria(
            @PathVariable UUID idCategoria,
            @RequestBody SubcategoriaRequest request ) {
        Subcategoria subcategoria = subcategoriaService.crear(idCategoria, request);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", subcategoria
        ));

    }

    @PutMapping("/{idCategoria}/subcategorias/{idSubcategoria}")
    public ResponseEntity<?> actualizarSubcategoria(
            @PathVariable UUID idCategoria, // Lo pedimos en la URL por prolijidad REST
            @PathVariable UUID idSubcategoria,
            @RequestBody SubcategoriaRequest request) {
        Subcategoria subcategoria = subcategoriaService.actualizar(idSubcategoria, request);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", subcategoria
        ));
    }

    @DeleteMapping("/{idCategoria}/subcategorias/{idSubcategoria}")
    public ResponseEntity<Void> eliminarSubcategoria(
            @PathVariable UUID idCategoria,
            @PathVariable UUID idSubcategoria) {
        subcategoriaService.eliminar(idSubcategoria);
        return ResponseEntity.noContent().build();
    }
}