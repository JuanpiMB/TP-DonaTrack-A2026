package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "bien")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Bien {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_bien;

    @NonNull
    @Column(nullable = false)
    private String descripcion;

    @NonNull
    @Column
    private String unidad;

    @NonNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_subcategoria", nullable = false)
    private Subcategoria subcategoria;

    @Column
    private String foto;

    @NonNull
    @Column(nullable = false)
    private Boolean esPerecedero;

    @NonNull
    @Column
    private Double pesoKg;

    @NonNull
    @Column
    private Double volumenM3;
}