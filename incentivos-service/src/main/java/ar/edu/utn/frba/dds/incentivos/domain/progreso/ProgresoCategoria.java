package ar.edu.utn.frba.dds.incentivos.domain.progreso;

import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "progreso_categoria")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProgresoCategoria {

  @Id
  private UUID donanteId;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "categoria_actual_id", nullable = false)
  private Categoria categoriaActual;

  public ProgresoCategoria(UUID donanteId, Categoria categoriaActual) {
    this.donanteId = donanteId;
    this.categoriaActual = categoriaActual;
  }
}