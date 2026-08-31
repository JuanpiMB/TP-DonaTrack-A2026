package ar.edu.utn.frba.dds.incentivos.domain.progreso;

import ar.edu.utn.frba.dds.incentivos.domain.misiones.Mision;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Converter;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "progreso_mision",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_progreso_mision_donante",
                        columnNames = "donante_id"
                )
        }
)
@Getter
@Setter
public class ProgresoMision {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID idProgresoMision;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "mision_id", nullable = false)
  private Mision mision;

  @Column(name = "donante_id", nullable = false)
  private UUID donanteId;

  @Column(nullable = false)
  private Double progresoActual = 0.0;

  @Column(nullable = false)
  private int objetivosActuales = 0;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(
          name = "progreso_mision_categorias_donadas",
          joinColumns = @JoinColumn(name = "progreso_mision_id")
  )
  @Column(name = "categoria", nullable = false)
  private Set<String> categoriasDonadas = new HashSet<>();

  @Convert(converter = YearMonthConverter.class)
  @Column(name = "ultimo_mes_racha")
  private YearMonth ultimoMesRacha;

  protected ProgresoMision() {
  }

  public ProgresoMision(
          Mision mision,
          UUID donanteId
  ) {
    this.mision = mision;
    this.donanteId = donanteId;
  }

  public boolean estaCompletada() {
    return objetivosActuales >= mision.getObjetivoMision();
  }

  @Converter
  public static class YearMonthConverter
          implements AttributeConverter<YearMonth, String> {

    @Override
    public String convertToDatabaseColumn(
            YearMonth attribute
    ) {
      return attribute != null
              ? attribute.toString()
              : null;
    }

    @Override
    public YearMonth convertToEntityAttribute(
            String dbData
    ) {
      return dbData != null
              ? YearMonth.parse(dbData)
              : null;
    }
  }
}