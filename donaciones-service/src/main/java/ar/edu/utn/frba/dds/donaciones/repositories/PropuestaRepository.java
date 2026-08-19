package ar.edu.utn.frba.dds.donaciones.repositories;


import ar.edu.utn.frba.dds.donaciones.domain.matchmaking.PropuestaAsignacion;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import com.fasterxml.jackson.databind.annotation.JsonAppend;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PropuestaRepository {
    @NonNull List<PropuestaAsignacion> propuestas = new ArrayList<>();
    private final AtomicLong contador = new AtomicLong(1);

    public List<PropuestaAsignacion> obtenerPropuestas(){
        return this.propuestas;
    }
    public PropuestaAsignacion obtenerPropuestaPorId(Long idPropuesta) {
        return this.propuestas.stream()
                .filter(p -> p.getIdPropuesta().equals(idPropuesta))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La propuesta de asignación no fue encontrada"));
    }

    public void añadirPropuestas(List<PropuestaAsignacion> nuevas){
        nuevas.forEach(p -> p.setIdPropuesta(contador.getAndIncrement()));
        this.propuestas.addAll(nuevas);
    }
}
