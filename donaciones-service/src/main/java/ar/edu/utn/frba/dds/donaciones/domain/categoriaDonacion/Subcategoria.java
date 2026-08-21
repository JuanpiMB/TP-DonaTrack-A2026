package ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Data
public class Subcategoria {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_subcategoria;

    @Column(nullable = false)
    private String nombre;

    @ManyToOne(fetch= FetchType.EAGER)
    @JoinColumn(name="categoria_id", referencedColumnName = "id_categoria")
    private Categoria categoria;

}
