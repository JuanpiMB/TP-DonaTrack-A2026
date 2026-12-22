package ar.edu.utn.frba.dds.incentivos.responses;

import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;

public record CategoriaResponse(
    String nombre,
    int nivel
) {

  public static CategoriaResponse from(Categoria categoria) {
    return new CategoriaResponse(
        categoria.getNombre(),
        categoria.getNivel()
    );
  }
}
