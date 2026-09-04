package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Donacion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idDonacion;

    @ManyToOne
    @JoinColumn(name="id_donante_asociado")
    private Donante donanteAsociado;

    @Column
    private String descripcionGeneral;

    @OneToMany( fetch =FetchType.EAGER, mappedBy = "donacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BienADonar> bienesDonados = new ArrayList<>();

    @OneToMany(fetch=FetchType.EAGER, mappedBy = "donacionAsociada", cascade = CascadeType.ALL)
    private List<DonacionResultante> donacionesResultantes = new ArrayList<>();

    @Column
    private LocalDate fechaDonacion = LocalDate.now();

    public Donacion(Donante donanteAsociado, List <BienADonar> bienesDonados){
        this.donanteAsociado = donanteAsociado;
        this.bienesDonados = bienesDonados;
    }

}
