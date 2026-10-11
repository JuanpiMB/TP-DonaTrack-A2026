package ar.edu.utn.frba.dds.donaciones.domain.bienes;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "bien_pendiente")
@Getter
@Setter
@NoArgsConstructor
public class BienPendiente {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_bien_pendiente;

    @Embedded
    private Bien bien;

    @Column(nullable = false)
    private Integer cantidad;

    @Column
    private Boolean esUsado;

    @Column
    private LocalDate fechaDeVencimiento;

    public BienPendiente(BienADonar origen) {
        this.bien = origen.getBien();
        this.cantidad = origen.getCantidad();
        this.esUsado = origen.getEsUsado();
        this.fechaDeVencimiento = origen.getFechaDeVencimiento();
    }

    public BienADonar aBienADonar() {
        BienADonar item = new BienADonar();
        item.setBien(bien);
        item.setCantidad(cantidad);
        item.setEsUsado(esUsado);
        item.setFechaDeVencimiento(fechaDeVencimiento);
        return item;
    }
}
