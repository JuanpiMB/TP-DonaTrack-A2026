package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.repositories.PropuestaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PropuestaService {
    PropuestaRepository propuestaRepository;

    public PropuestaService(PropuestaRepository propuestaRepository){
        this.propuestaRepository = propuestaRepository;
    }

    public List<PropuestaAsignacion> obtenerPropuestas(){
        return propuestaRepository.obtenerPropuestas();
    }

    public void añadirPropuestas(List<PropuestaAsignacion> propuestas){
        propuestaRepository.añadirPropuestas(propuestas);
    }

}
