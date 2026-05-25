package ar.edu.utn.frba.dds.donaciones.domain.entidades;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.List;

@Data
public class EntidadBeneficiaria {

    private String razonSocial;
    private String direccion;
    private List<Necesidad> necesidades;
    private List<Representante> representantes;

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


