package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import ar.edu.utn.frba.dds.donaciones.domain.enums.EstadoDonacion;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="donaciones_resultantes")
@Setter
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DonacionResultante {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_donacion_resultante;

    @ManyToOne
    @JoinColumn(name = "id_donacion")
    private Donacion donacionAsociada;

    @OneToOne
    @JoinColumn(name = "id_bien_a_donar")
    private BienADonar bienADonar;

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

    public DonacionResultante(Donacion donacion, BienADonar bienADonar) {
        this.donacionAsociada = donacion;
        this.bienADonar = bienADonar;
    }


    //----------------------------- METODOS ------------------------------

    public void agregarEstadoAlHistorial(HistorialEstados nuevo){
        historialEstados.add(nuevo);
    }
}
