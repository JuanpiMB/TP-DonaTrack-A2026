package ar.edu.utn.frba.dds.incentivos.domain.rankings;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ranking_mensual")
@IdClass(RankingMensualId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RankingMensual {

    @Id
    @Column(
            name = "mes",
            nullable = false
    )
    private int mes;

    @Id
    @Column(
            name = "anio",
            nullable = false
    )
    private int anio;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "entrada_ranking",
            joinColumns = {
                    @JoinColumn(
                            name = "ranking_mes",
                            referencedColumnName = "mes"
                    ),
                    @JoinColumn(
                            name = "ranking_anio",
                            referencedColumnName = "anio"
                    )
            },
            uniqueConstraints = {
                    @UniqueConstraint(
                            name = "uk_entrada_ranking_posicion",
                            columnNames = {
                                    "ranking_mes",
                                    "ranking_anio",
                                    "posicion"
                            }
                    ),
                    @UniqueConstraint(
                            name = "uk_entrada_ranking_donante",
                            columnNames = {
                                    "ranking_mes",
                                    "ranking_anio",
                                    "donante_id"
                            }
                    )
            }
    )
    @OrderBy("posicion ASC")
    private List<EntradaRanking> entradas =
            new ArrayList<>();

    public RankingMensual(
            int mes,
            int anio,
            List<EntradaRanking> entradas
    ) {

        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException(
                    "El mes debe estar entre 1 y 12"
            );
        }

        if (anio <= 0) {
            throw new IllegalArgumentException(
                    "El año debe ser mayor a cero"
            );
        }

        this.mes = mes;
        this.anio = anio;

        this.entradas =
                entradas != null
                        ? new ArrayList<>(entradas)
                        : new ArrayList<>();
    }

    public List<EntradaRanking> top3() {

        return entradas.stream()
                .filter(
                        entrada ->
                                entrada.getPosicion() <= 3
                )
                .sorted(
                        Comparator.comparingInt(
                                EntradaRanking::getPosicion
                        )
                )
                .toList();
    }
}