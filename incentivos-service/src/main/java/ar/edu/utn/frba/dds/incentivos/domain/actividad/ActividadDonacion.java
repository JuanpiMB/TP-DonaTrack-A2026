package ar.edu.utn.frba.dds.incentivos.domain.actividad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "actividad_donacion")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ActividadDonacion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_actividad")
    private UUID idActividad;

    @Column(name = "donacion_id", nullable = false, unique = true)
    private UUID donacionId;

    @Column(name = "donante_id", nullable = false)
    private UUID donanteId;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "total_bienes", nullable = false)
    private int totalBienes;

    @Column(name = "categoria_nombre")
    private String categoriaNombre;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "entidad_id")
    private UUID entidadId;

    public ActividadDonacion(
            UUID donacionId,
            UUID donanteId,
            LocalDate fecha,
            int totalBienes,
            String categoriaNombre,
            String estado,
            UUID entidadId
    ) {
        this.donacionId = donacionId;
        this.donanteId = donanteId;
        this.fecha = fecha;
        this.totalBienes = totalBienes;
        this.categoriaNombre = categoriaNombre;
        this.estado = estado;
        this.entidadId = entidadId;
    }

    public void actualizarEstado(String estado) {
        this.estado = estado;
    }

    public void asignarEntidad(UUID entidadId) {
        this.entidadId = entidadId;
    }
}