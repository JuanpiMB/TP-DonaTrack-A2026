package ar.edu.utn.frba.dds.webclient.services;

import ar.edu.utn.frba.dds.webclient.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.donaciones.SubcategoriaDTO;
import ar.edu.utn.frba.dds.webclient.dto.views.publico.CatalogoVista;
import ar.edu.utn.frba.dds.webclient.exceptions.ServicioException;
import java.text.Collator;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CatalogoService {

  private static final Map<String, String> ICONOS = Map.ofEntries(
      Map.entry("aliment", "alimentos"),
      Map.entry("comida", "alimentos"),
      Map.entry("vestimenta", "vestimenta"),
      Map.entry("ropa", "vestimenta"),
      Map.entry("calzado", "vestimenta"),
      Map.entry("mobiliario", "mobiliario"),
      Map.entry("mueble", "mobiliario"),
      Map.entry("abrigo", "abrigo"),
      Map.entry("frazada", "abrigo"),
      Map.entry("medic", "salud"),
      Map.entry("salud", "salud"),
      Map.entry("higiene", "higiene"),
      Map.entry("limpieza", "higiene"),
      Map.entry("juguete", "juguetes"),
      Map.entry("libro", "libros"),
      Map.entry("escolar", "libros"),
      Map.entry("utiles", "libros"));

  private final CategoriasPublicasApiService categoriasPublicasApiService;

  public CatalogoVista armar() {
    List<CategoriaDTO> categorias;
    try {
      categorias = categoriasPublicasApiService.obtenerCategorias();
    } catch (ServicioException e) {
      return CatalogoVista.noDisponible();
    }

    Collator orden = Collator.getInstance(Locale.forLanguageTag("es-AR"));
    List<CatalogoVista.Categoria> vistas = categorias.stream()
        .filter(c -> c.getNombre() != null)
        .map(c -> new CatalogoVista.Categoria(c.getIdCategoria(), c.getNombre(), icono(c.getNombre()),
            subcategorias(c, orden)))
        .toList();
    int total = vistas.stream().mapToInt(c -> c.subcategorias().size()).sum();
    return new CatalogoVista(vistas, total, false);
  }

  private List<String> subcategorias(CategoriaDTO categoria, Collator orden) {
    if (categoria.getSubcategorias() == null) {
      return List.of();
    }
    return categoria.getSubcategorias().stream()
        .map(SubcategoriaDTO::getNombre)
        .filter(Objects::nonNull)
        .sorted(Comparator.comparing(nombre -> nombre, orden))
        .toList();
  }

  private String icono(String nombre) {
    String clave = Normalizer.normalize(nombre, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .toLowerCase(Locale.ROOT);
    return ICONOS.entrySet().stream()
        .filter(e -> clave.contains(e.getKey()))
        .map(Map.Entry::getValue)
        .findFirst()
        .orElse("generico");
  }
}
