package ar.edu.utn.frba.dds.donaciones.domain.entidades;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.List;

@Data
public class EntidadBeneficiaria {

    @NonNull private Long idEntidadBeneficiaria;
    @NonNull private String razonSocial;
    @NonNull private String direccion;
    @NonNull private List<Necesidad> necesidades;
    @NonNull private List<Representante> representantes;
    private Integer cantidadDonacionesTrimestre;
    private Double latitud;
    private Double longitud;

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


