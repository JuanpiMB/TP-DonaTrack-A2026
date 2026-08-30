package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "donaciones_resultantes")
@Setter
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DonacionResultante {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_donacion_resultante;

    @ManyToOne
    @JoinColumn(name = "id_donacion")
    @JsonIgnore
    private Donacion donacionAsociada;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_subcategoria", nullable = false)
    private Subcategoria subcategoria;

    @OneToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "donacion_resultante_bienes",
            joinColumns = @JoinColumn(name = "id_donacion_resultante"),
            inverseJoinColumns = @JoinColumn(name = "id_bien_a_donar")
    )
    private List<BienADonar> bienesADonar = new ArrayList<>();

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoDonacion estado;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "historial_estados",
            joinColumns = @JoinColumn(name = "id_donacion_resultante")
    )
    @OrderColumn(name = "orden")
    private List<HistorialEstados> historialEstados = new ArrayList<>();

    // Constructor para inicializar una DonacionResultante agrupada por Subcategoría
    public DonacionResultante(Donacion donacionAsociada, Subcategoria subcategoria, List<BienADonar> bienesADonar) {
        this.donacionAsociada = donacionAsociada;
        this.subcategoria = subcategoria;
        this.bienesADonar = bienesADonar != null ? bienesADonar : new ArrayList<>();
        this.estado = EstadoDonacion.EN_DEPOSITO;
        this.historialEstados = new ArrayList<>();
    }

    //----------------------------- MÉTODOS ------------------------------

    public void agregarEstadoAlHistorial(HistorialEstados nuevo) {
        this.historialEstados.add(nuevo);
    }
}