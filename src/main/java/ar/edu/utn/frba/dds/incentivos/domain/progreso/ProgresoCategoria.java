package ar.edu.utn.frba.dds.incentivos.domain.progreso;

import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import lombok.Data;
import lombok.NonNull;

@Data
public class ProgresoCategoria {

  @NonNull private Long donanteId;
  @NonNull private Categoria categoriaActual;
}
