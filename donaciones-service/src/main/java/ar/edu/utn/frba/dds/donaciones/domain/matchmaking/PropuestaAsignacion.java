package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoPropuesta;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name="propuesta_asignacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Data
public class PropuestaAsignacion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_propuesta;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_donacion_resultante", nullable = false)
    private DonacionResultante donacion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json", nullable = false)
    private List<RankingAlgoritmo> posiblesRankings;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPropuesta estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_entidad_final")
    private EntidadBeneficiaria entidadFinal;


    public PropuestaAsignacion(DonacionResultante donacion, List<RankingAlgoritmo> rankings){
        this.donacion = donacion;
        this.posiblesRankings = rankings;
        this.estado = EstadoPropuesta.PENDIENTE;
    }

    public boolean tieneCandidatos() {
        return posiblesRankings != null && posiblesRankings.stream()
                .anyMatch(ranking -> ranking.getNecesidades() != null && !ranking.getNecesidades().isEmpty());
    }

    public void propuestaResuelta(EntidadBeneficiaria entidadFinal) {
        this.estado = EstadoPropuesta.CONFIRMADA;
        this.entidadFinal = entidadFinal;
    }
}