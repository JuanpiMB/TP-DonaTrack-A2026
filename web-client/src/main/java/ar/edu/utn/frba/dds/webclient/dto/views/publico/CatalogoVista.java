package ar.edu.utn.frba.dds.webclient.dto.views.publico;

import java.util.List;
import java.util.UUID;

public record CatalogoVista(List<Categoria> categorias, int totalSubcategorias, boolean conError) {

  public record Categoria(UUID id, String nombre, String icono, List<String> subcategorias) {
  }

  public static CatalogoVista noDisponible() {
    return new CatalogoVista(List.of(), 0, true);
  }
}
