package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.estados.HistorialEstados;
import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "donaciones_resultantes")
@Setter
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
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

    @Column(name = "es_usado")
    private Boolean esUsado;

    // Sin cascade: el BienADonar es de la Donacion (lo persiste y lo borra ella)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_bien_a_donar", nullable = false)
    private BienADonar bienADonar;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Setter(AccessLevel.PACKAGE)
    private EstadoDonacion estado;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "historial_estados",
            joinColumns = @JoinColumn(name = "id_donacion_resultante")
    )
    @OrderColumn(name = "orden")
    private List<HistorialEstados> historialEstados = new ArrayList<>();

    public DonacionResultante(Donacion donacionAsociada, BienADonar bienADonar) {
        this.donacionAsociada = donacionAsociada;
        this.bienADonar = bienADonar;
        this.subcategoria = bienADonar.getBien().getSubcategoria();
        this.esUsado = bienADonar.getEsUsado();
        this.estado = EstadoDonacion.EN_DEPOSITO;
        this.historialEstados = new ArrayList<>();
    }

    //----------------------------- MÉTODOS ------------------------------

    public void agregarEstadoAlHistorial(HistorialEstados nuevo) {
        this.historialEstados.add(nuevo);
    }
}