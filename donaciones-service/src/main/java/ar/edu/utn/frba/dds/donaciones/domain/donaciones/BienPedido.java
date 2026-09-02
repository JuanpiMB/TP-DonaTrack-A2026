package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "bien_pedido")
@Getter
@Setter
public class BienPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_bien_pedido;

    @Embedded
    private Bien bienSolicitado;

    @Column(nullable = false)
    private Integer cantidadSolicitada;
}