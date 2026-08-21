package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name="bien")
@Data
public class Bien {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_bien;

    @Column
    private String descripcion;

    @Column
    private String unidad;

    @OneToOne
    @JoinColumn(name = "id_subcategoria", referencedColumnName = "id_subcategoria")
    private Subcategoria subcategoria;

    @Column
    private String foto;

    @Column(nullable = false)
    private Boolean esPerecedero;

    @Column
    private Double pesoKg;

    @Column
    private Double volumenM3;
}
