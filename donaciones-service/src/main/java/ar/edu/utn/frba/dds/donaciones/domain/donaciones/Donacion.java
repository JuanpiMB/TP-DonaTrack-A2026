package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Donacion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idDonacion;

    @OneToOne
    @JoinColumn(name="id_donante_asociado", referencedColumnName = "id_donante")
    private Donante donanteAsociado;

    @Column
    private String descripcionGeneral;

    @OneToMany(fetch=FetchType.EAGER, mappedBy = "donacion")
    private List<BienADonar> bienesDonados;

    @OneToMany(fetch=FetchType.EAGER, mappedBy = "donacion_resultante")
    private List<DonacionResultante> donacionesResultantes;

    @Column
    private LocalDate fechaDonacion = LocalDate.now();

    public Donacion(Donante donanteAsociado, List <BienADonar> bienesDonados){
        this.donanteAsociado = donanteAsociado;
        this.bienesDonados = bienesDonados;
    }

}
