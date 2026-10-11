package ar.edu.utn.frba.dds.donaciones.config;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Categoria;
import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.SubcategoriaRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CategoriasDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CategoriasDataInitializer.class);

    // catalogo incial
    private static final Map<String, List<String>> CATALOGO = new LinkedHashMap<>();

    static {
        CATALOGO.put("Alimentos", List.of("Fideos secos", "Arroz", "Legumbres secas", "Aceite vegetal", "Conservas"));
        CATALOGO.put("Vestimenta", List.of("Camperas de abrigo", "Remeras", "Pantalones", "Ropa infantil"));
        CATALOGO.put("Mobiliario", List.of("Sillas", "Mesas", "Bancos", "Estanterías"));
        CATALOGO.put("Abrigo", List.of("Frazadas", "Colchones", "Mantas térmicas"));
    }

    private final CategoriaRepository categoriaRepository;
    private final SubcategoriaRepository subcategoriaRepository;

    public CategoriasDataInitializer(CategoriaRepository categoriaRepository,
                                     SubcategoriaRepository subcategoriaRepository) {
        this.categoriaRepository = categoriaRepository;
        this.subcategoriaRepository = subcategoriaRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        CATALOGO.forEach((nombreCategoria, subcategorias) -> {
            // si ya existe la usa; si no, la crea
            Categoria categoria = categoriaRepository.findByNombre(nombreCategoria)
                    .orElseGet(() -> categoriaRepository.save(new Categoria(nombreCategoria)));

            for (String nombreSubcategoria : subcategorias) {
                // el nombre de subcategoría es único en toda la base: si ya está, no la repite
                if (!subcategoriaRepository.existsByNombre(nombreSubcategoria)) {
                    subcategoriaRepository.save(new Subcategoria(nombreSubcategoria, categoria));
                    log.info("Se creó la subcategoría {} en {}", nombreSubcategoria, nombreCategoria);
                }
            }
        });
    }
}