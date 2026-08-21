package ar.edu.utn.frba.dds.incentivos.domain.misiones;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.incentivos.domain.insignias.Insignia;
import ar.edu.utn.frba.dds.incentivos.domain.progreso.ProgresoMision;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mision")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class Mision {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID idMision;

  @Column(nullable = false)
  private String titulo;

  @Column(nullable = false)
  private String nombre;

  @Column(nullable = false)
  private String descripcion;

  @ManyToOne
  @JoinColumn(name = "categoria_id", nullable = false)
  private Categoria categoria;

  @ManyToOne(
          cascade = {
                  CascadeType.PERSIST,
                  CascadeType.MERGE
          }
  )
  @JoinColumn(name = "insignia_id", nullable = false)
  private Insignia insignia;

  @Column(nullable = false)
  private int objetivoMision;

  protected Mision(
          String titulo,
          String nombre,
          String descripcion,
          Categoria categoria,
          Insignia insignia,
          int objetivoMision
  ) {
    this.titulo = titulo;
    this.nombre = nombre;
    this.descripcion = descripcion;
    this.categoria = categoria;
    this.insignia = insignia;
    this.objetivoMision = objetivoMision;
  }

  public abstract void evaluarConDonacion(
          DonacionAsignadaEventoDTO donacion,
          ProgresoMision progreso
  );

  public boolean puedePerderProgreso() {
    return false;
  }

  public void recalcularSiPierde(
          ProgresoMision progreso,
          LocalDateTime ahora
  ) {
  }
}