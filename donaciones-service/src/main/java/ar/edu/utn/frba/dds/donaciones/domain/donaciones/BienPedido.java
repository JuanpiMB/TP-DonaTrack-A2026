package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class BienPedido {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_bien_pedido;

    @ManyToOne
    @JoinColumn(name="id_bien")
    private Bien bienSolicitado;

    @Column(nullable = false)
    private Integer cantidadSolicitada;
}
