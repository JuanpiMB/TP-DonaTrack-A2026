package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import lombok.NonNull;
import org.hibernate.annotations.Cache;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
public class BienADonar {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_bien_a_donar;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name="id_bien")
    private Bien bien;

    @ManyToOne
    @JoinColumn(name="id_donacion")
    private Donacion donacion;

    @Column(nullable = false)
    private Integer cantidad;

    @Column
    private Boolean esUsado;

    @Column
    private LocalDate fechaDeVencimiento;

    public boolean estaVencido(){
        return fechaDeVencimiento != null && fechaDeVencimiento.isBefore(LocalDate.now());
    }
}
