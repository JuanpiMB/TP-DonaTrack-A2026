package ar.edu.utn.frba.dds.incentivos.domain.progreso;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Categoria;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.Set;

import ar.edu.utn.frba.dds.incentivos.domain.misiones.Mision;
import lombok.*;

@Data
public class ProgresoMision {

  @NonNull private Mision mision;
  @NonNull private Long donanteId;
  private Double progresoActual = 0.0;
  private int objetivosActuales = 0;
  private Set<Categoria> categoriasDonadas = new HashSet<>();
  private YearMonth ultimoMesRacha;

  public boolean estaCompletada() {
    return objetivosActuales >= mision.getObjetivoMision();
  }
}