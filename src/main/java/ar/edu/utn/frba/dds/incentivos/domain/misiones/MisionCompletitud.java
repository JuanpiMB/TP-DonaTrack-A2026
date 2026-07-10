package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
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
  public void evaluarConDonacion(DonacionResultante donacion, ProgresoMision progreso) {
    BienADonar bienADonar = donacion.getBienADonar();

    if (bienADonar == null || bienADonar.getBien() == null) {
      return;
    }

    Bien bien = bienADonar.getBien();

    if (bien.getSubcategoria() == null || bien.getSubcategoria().getCategoria() == null) {
      return;
    }

    progreso.getCategoriasDonadas().add(bien.getSubcategoria().getCategoria());
    progreso.setObjetivosActuales(progreso.getCategoriasDonadas().size());
  }
}