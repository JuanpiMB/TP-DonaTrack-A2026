package ar.edu.utn.frba.dds.donaciones.domain.entidades;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="entidad_beneficiaria")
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

    @JsonIgnore
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "entidad", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Necesidad> necesidades = new ArrayList<>();

    @JsonIgnore
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "id_entidad_beneficiaria")
    @NonNull private List<Representante> representantes = new ArrayList<>();

    @Column(nullable = false)
    private Integer cantidadDonacionesTrimestre = 0;

    @Column
    private Double latitud;

    @Column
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


