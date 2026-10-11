package ar.edu.utn.frba.dds.donaciones.domain.donaciones;

import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienADonar;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienPendiente;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Lo que el donante carga desde su cuenta. Recién es una Donacion cuando el admin
// confirma que los bienes llegaron al depósito.
@Entity
@Table(name = "donacion_pendiente")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DonacionPendiente {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idDonacionPendiente;

    @ManyToOne
    @JoinColumn(name = "id_donante", nullable = false)
    private Donante donante;

    @Column
    private String descripcionGeneral;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "id_donacion_pendiente")
    private List<BienPendiente> bienes = new ArrayList<>();

    @Column
    private LocalDate fechaCarga = LocalDate.now();

    public DonacionPendiente(Donante donante, String descripcionGeneral, List<BienPendiente> bienes) {
        this.donante = donante;
        this.descripcionGeneral = descripcionGeneral;
        this.bienes = bienes;
    }

    public List<BienADonar> aBienesADonar() {
        List<BienADonar> items = new ArrayList<>();
        for (BienPendiente bien : bienes) {
            items.add(bien.aBienADonar());
        }
        return items;
    }
}
