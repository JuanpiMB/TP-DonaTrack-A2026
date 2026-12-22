package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Entity
@Table(name = "categoria_incentivo")
@Data
public class Categoria {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID idCategoria;

  @Column(nullable = false)
  private String nombre;

  @Column(nullable = false, unique = true)
  private Integer nivel;

  @OneToMany(
          mappedBy = "categoria",
          fetch = FetchType.EAGER,
          cascade = CascadeType.ALL
  )
  @OrderColumn(name = "orden_en_categoria")
  private List<Mision> listaMisiones = new ArrayList<>();

  protected Categoria() {
  }

  public Categoria(String nombre, Integer nivel) {
    this.nombre = nombre;
    this.nivel = nivel;
  }

  public void agregarMision(Mision mision) {
    listaMisiones.add(mision);
  }
}