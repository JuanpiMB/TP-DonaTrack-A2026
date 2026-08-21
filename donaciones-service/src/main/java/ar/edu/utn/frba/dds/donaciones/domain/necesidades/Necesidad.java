package ar.edu.utn.frba.dds.donaciones.domain.necesidades;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "necesidad")
@Getter
@Setter
public class Necesidad {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_necesidad;

    @ManyToOne
    @JoinColumn(name = "id_entidad_beneficiaria")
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

    public boolean estaSatisfecha(){
        return true;
    }

}
