package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import jakarta.persistence.Entity;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;

@Entity
@DiscriminatorValue("COMPLETITUD")
@Getter
public class MisionCompletitud extends Mision {

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(
          name = "mision_completitud_categorias_objetivo",
          joinColumns = @JoinColumn(name = "mision_id"),
          inverseJoinColumns = @JoinColumn(name = "categoria_id")
  )
  private Set<Categoria> categoriasObjetivo = new HashSet<>();

  protected MisionCompletitud() {
  }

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
  public void evaluarConDonacion(
          DonacionAsignadaEventoDTO donacion,
          ProgresoMision progreso
  ) {
    String categoria = donacion.getCategoriaNombre();

    if (categoria == null || categoria.isBlank()) {
      return;
    }

    progreso.getCategoriasDonadas().add(categoria);
    progreso.setObjetivosActuales(
            progreso.getCategoriasDonadas().size()
    );
  }
}