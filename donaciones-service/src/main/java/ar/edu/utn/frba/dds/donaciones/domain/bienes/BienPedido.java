package ar.edu.utn.frba.dds.donaciones.domain.bienes;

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

    @Column
    private Integer cantidadCubierta = 0;

    public boolean estaSatisfecho() {
        if (this.cantidadSolicitada == null) {
            return false;
        }
        return this.cantidadCubierta != 0 && this.cantidadCubierta >= this.cantidadSolicitada;
    }

    public void registrarAporte(Integer cantidad) {
        if (this.cantidadCubierta == null) {
            this.cantidadCubierta = 0;
        }
        this.cantidadCubierta += cantidad;
    }

    public void reiniciarCobertura() {
        this.cantidadCubierta = 0;
    }
}