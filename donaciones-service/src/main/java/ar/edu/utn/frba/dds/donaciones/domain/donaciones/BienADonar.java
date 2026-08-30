package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import lombok.NonNull;
import org.hibernate.annotations.Cache;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name="bien_a_donar")
@Getter
@Setter
public class BienADonar {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_bien_a_donar;

    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "id_bien")
    private Bien bien;

    @ManyToOne
    @JoinColumn(name="id_donacion")
    @JsonIgnore
    private Donacion donacion;

    @Column(nullable = false)
    private Integer cantidad;

    @Column
    private Boolean esUsado;

    @Column(nullable = true)
    private LocalDate fechaDeVencimiento;

    public boolean estaVencido(){
        return fechaDeVencimiento != null && fechaDeVencimiento.isBefore(LocalDate.now());
    }
}
