package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import java.util.Set;
import lombok.Getter;

@Getter
public class MisionCompletitud extends Mision {

  private Set<Categoria> categoriasObjetivo;

  public MisionCompletitud(
          String titulo,
          String nombre,
          String descripcion,
          Categoria categoria,
          Insignia insignia,
          int objetivoMision,
          Set<Categoria> categoriasObjetivo
  ) {
    super(titulo, nombre, descripcion, categoria, insignia, objetivoMision);
    this.categoriasObjetivo = categoriasObjetivo;
  }

  @Override
  public void evaluarConDonacion(DonacionAsignadaEventoDTO donacion, ProgresoMision progreso) {
    String categoria = donacion.getCategoriaNombre();

    if (categoria == null || categoria.isBlank()) {
      return;
    }

    progreso.getCategoriasDonadas().add(categoria);
    progreso.setObjetivosActuales(progreso.getCategoriasDonadas().size());
  }
}
