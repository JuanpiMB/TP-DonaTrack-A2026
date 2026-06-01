package ar.edu.utn.frba.dds.donaciones.repositories;


import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import com.fasterxml.jackson.databind.annotation.JsonAppend;
import lombok.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Repository
public class PropuestaRepository {
    @NonNull List<PropuestaAsignacion> propuestas = new ArrayList<>();

    public List<PropuestaAsignacion> obtenerPropuestas(){
        return this.propuestas;
    }

    public void añadirPropuestas(List<PropuestaAsignacion> propuestas){
        this.propuestas.addAll(propuestas);
    }
}
