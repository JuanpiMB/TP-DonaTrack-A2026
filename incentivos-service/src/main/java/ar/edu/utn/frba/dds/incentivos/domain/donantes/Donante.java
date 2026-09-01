package ar.edu.utn.frba.dds.incentivos.domain.donantes;

import ar.edu.utn.frba.dds.incentivos.domain.insignias.InsigniaObtenida;
import ar.edu.utn.frba.dds.incentivos.domain.metricas.MetricasDonante;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Categoria;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.Mision;
import ar.edu.utn.frba.dds.incentivos.domain.misiones.MisionCumplida;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "donante")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Donante {

    /*
     * Este ID no se genera dentro de Incentivos.
     *
     * Es el mismo UUID con el que el Servicio de
     * Donaciones identifica al donante.
     */
    @Id
    @Column(
            name = "id_donante",
            nullable = false
    )
    private UUID id;

    @Column(
            name = "id_usuario",
            unique = true
    )
    private UUID idUsuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_categoria")
    private Categoria categoriaActual;

    @OneToMany(
            mappedBy = "donante",
            fetch = FetchType.LAZY
    )
    private List<InsigniaObtenida> insigniasObtenidas =
            new ArrayList<>();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_mision_activa")
    private Mision misionActiva;

    @OneToMany(
            mappedBy = "donante",
            fetch = FetchType.LAZY
    )
    private List<MisionCumplida> misionesCumplidas =
            new ArrayList<>();

    @OneToOne(
            mappedBy = "donante",
            fetch = FetchType.LAZY
    )
    private MetricasDonante metricas;

    public Donante(
            UUID id
    ) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "El id del donante no puede ser null"
            );
        }

        this.id = id;
    }

    public void asignarUsuario(
            UUID idUsuario
    ) {
        this.idUsuario = idUsuario;
    }

    public void asignarCategoriaActual(
            Categoria categoriaActual
    ) {
        this.categoriaActual = categoriaActual;
    }

    public void asignarMisionActiva(
            Mision misionActiva
    ) {
        this.misionActiva = misionActiva;
    }

    public void completarMisionActiva() {
        this.misionActiva = null;
    }

    /*
     * Operación que figura explícitamente en el DCL.
     *
     * La FK se sigue persistiendo desde
     * InsigniaObtenida, que es el lado propietario
     * de la relación.
     */
    public void otorgarInsignia(
            InsigniaObtenida insigniaObtenida
    ) {

        if (insigniaObtenida == null) {
            throw new IllegalArgumentException(
                    "La insignia obtenida no puede ser null"
            );
        }

        insigniasObtenidas.add(
                insigniaObtenida
        );
    }
}