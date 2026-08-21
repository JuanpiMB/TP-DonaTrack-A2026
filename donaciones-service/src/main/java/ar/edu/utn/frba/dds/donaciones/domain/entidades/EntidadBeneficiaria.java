package ar.edu.utn.frba.dds.donaciones.domain.entidades;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="entidad beneficiaria")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Data
public class EntidadBeneficiaria {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id_entidad_beneficiaria;

    @Column(nullable = false)
    private String razonSocial;

    @Column(nullable = false)
    private String direccion;

    @ElementCollection
    @CollectionTable(
            name = "necesidades",
            joinColumns = @JoinColumn(name = "id_necesidad")
    )
    private List<Necesidad> necesidades;

    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "representante", referencedColumnName = "id_representante")
    @NonNull private List<Representante> representantes;

    @Column(nullable = false)
    private Integer cantidadDonacionesTrimestre;

    @Column(nullable = false)
    private Double latitud;

    @Column(nullable = false)
    private Double longitud;

   public EntidadBeneficiaria(String razonSocial, String direccion, List<Necesidad> necesidades){
       this.razonSocial = razonSocial;
       this.direccion = direccion;
       this.necesidades = necesidades;
   }

    public void agregarNecesidad(Necesidad necesidad){
        necesidades.add(necesidad);
    }
    public void eliminarNecesidad(Necesidad necesidad){
        necesidades.remove(necesidad);
    }

    public void agregarRepresentate(Representante representante){
        representantes.add(representante);
    }

    public void eliminarRepresentante(Representante representante){
        representantes.remove(representante);
    }
}


