package ar.edu.utn.frba.dds.incentivos.models.entities;

import lombok.Data;
import lombok.NonNull;

@Data
public class ProgresoCategoria {

  @NonNull private Long donanteId;
  @NonNull private Categoria categoriaActual;
}
