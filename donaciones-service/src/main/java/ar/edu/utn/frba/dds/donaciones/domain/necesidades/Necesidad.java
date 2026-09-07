package ar.edu.utn.frba.dds.donaciones.domain.necesidades;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.bienes.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "necesidad")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Necesidad {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_necesidad;

    @ManyToOne
    @JoinColumn(name = "id_entidad_beneficiaria")
    @JsonIgnore
    private EntidadBeneficiaria entidad;

    @Column
    private String descripcion;

    @ManyToOne
    @JoinColumn(name = "id_subcategoria")
    private Subcategoria subcategoria;


    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "id_necesidad")
    private List<BienPedido> bienesPedidos = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Periodo periodo;

    @Column(nullable = false)
    private boolean esExtraordinaria;

    //----------------------------- METODOS ------------------------------

    public Necesidad(EntidadBeneficiaria entidad, Subcategoria subcategoria, String descripcion, List<BienPedido> bienes, Periodo periodo, Boolean esExtraordinaria){
        this.entidad = entidad;
        this.subcategoria = subcategoria;
        this.descripcion = descripcion;
        this.bienesPedidos = bienes;
        this.periodo = periodo;
        this.esExtraordinaria = esExtraordinaria;
    }

    public boolean estaSatisfecha() {
        if (!Boolean.TRUE.equals(this.esExtraordinaria)) {
            return false;
        }

        if (this.bienesPedidos == null || this.bienesPedidos.isEmpty()) {
            return false;
        }

        // Una necesidad extraordinaria está satisfecha si TODOS los bienes pedidos fueron cubiertos
        return this.bienesPedidos.stream()
                .allMatch(BienPedido::estaSatisfecho);
    }

}
