package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class BienPedido {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_bien_pedido;

    @OneToOne
    @JoinColumn(name="id_bien", referencedColumnName = "id_name")
    private Bien bienSolicitado;

    @Column(nullable = false)
    private Integer cantidadSolicitada;
}
