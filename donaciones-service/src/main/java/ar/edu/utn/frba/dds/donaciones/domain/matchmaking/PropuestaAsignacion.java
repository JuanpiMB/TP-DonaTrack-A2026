package ar.edu.utn.frba.dds.donaciones.domain.matchmaking;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.TransicionadorEstados;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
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

    // Mapea a una columna JSON
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json", nullable = false)
    private List<RankingAlgoritmo> posiblesRankings;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPropuesta estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_entidad_final")
    private EntidadBeneficiaria entidadFinal;


    public PropuestaAsignacion(DonacionResultante donacion, List<RankingAlgoritmo> rankings, EstadoPropuesta estado){
        this.donacion = donacion;
        this.posiblesRankings = rankings;
        this.estado = estado;
    }

    public void propuestaResuelta(EntidadBeneficiaria entidadFinal) {
        this.estado = EstadoPropuesta.CONFIRMADA;
        this.entidadFinal = entidadFinal;

        TransicionadorEstados.transicionar(
                this.donacion,
                EstadoDonacion.ASIGNACION_REALIZADA,
                null,
                "Asignación confirmada por propuesta");
    }
}
