
package ar.edu.utn.frba.dds.donaciones.domain.bienes;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import jakarta.persistence.*;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Bien {

    // No persistimos Bien como un catálogo específico.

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

    // Información opcional del bien.
    // Si se desconoce, puede quedar en null.

    @Column
    private Double pesoKg;

    @Column
    private Double volumenM3;
}
