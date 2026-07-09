package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import java.util.Set;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import lombok.Getter;

@Getter
public class MisionCompletitud extends Mision {

  private Set<Categoria> categoriasObjetivo;

  public MisionCompletitud(String titulo, String nombre, String descripcion, Categoria categoria, Insignia insignia, int objetivoMision, Set<Categoria> categoriasObjetivo) {
    super(titulo, nombre, descripcion, categoria, insignia, objetivoMision);
    this.categoriasObjetivo = categoriasObjetivo;
  }

  @Override
  public void evaluarConDonacion(DonacionResultante donacion, ProgresoMision progreso) {
    Bien bien = donacion.getBienADonar().getBien();
    if (bien == null || bien.getSubcategoria() == null || bien.getSubcategoria().getCategoria() == null) {
      return;
    }
    progreso.getCategoriasDonadas().add(bien.getSubcategoria().getCategoria());
    progreso.setObjetivosActuales(progreso.getCategoriasDonadas().size());
  }

}
