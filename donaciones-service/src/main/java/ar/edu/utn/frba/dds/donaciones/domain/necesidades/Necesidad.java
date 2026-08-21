package ar.edu.utn.frba.dds.donaciones.domain.necesidades;

import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.DonacionResultante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.mapping.Join;

import java.util.List;
import java.util.UUID;

@Embeddable
@Data
public class Necesidad {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_necesidad;

    @OneToOne
    @JoinColumn(name="entidad", referencedColumnName = "id_entidad")
    private EntidadBeneficiaria entidad;

    @Column
    private String descripcion;

    @OneToOne
    @JoinColumn(name="subcategoria", referencedColumnName = "id_subcategoria")
    private Subcategoria subcategoria;

    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name="bienes_pedidos", referencedColumnName = "id_bien_pedido")
    private List<BienPedido> bienesPedidos;

    @Enumerated(EnumType.STRING)
    private Periodo periodo;

    @Column(nullable = false)
    private boolean esExtraordinaria;

    //----------------------------- METODOS ------------------------------

    public boolean estaSatisfecha(){
        return true;
    }

}
