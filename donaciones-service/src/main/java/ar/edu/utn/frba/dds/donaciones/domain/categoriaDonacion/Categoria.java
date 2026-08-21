package ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Data
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_categoria;

    @Column(nullable = false)
    private String nombre;
}
