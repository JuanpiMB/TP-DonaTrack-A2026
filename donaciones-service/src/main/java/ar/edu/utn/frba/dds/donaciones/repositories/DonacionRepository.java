package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import lombok.Data;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.DoublePredicate;

@Repository
@Data
public class DonacionRepository {
    @NonNull List<Donacion> donacionesHechas = new ArrayList<>();

    public List<Donacion> obtenerDonaciones(){
        return donacionesHechas;
    }

    public Donacion guardarDonacion (Donacion donacion){
        donacionesHechas.add(donacion);
        return donacion;
    }

    public Donacion modificarDonacion (Donacion donacion){
        Donacion donacionAModificar = eliminarDonacion(donacion.getIdDonacion());
        donacion.setDescripcionGeneral(donacionAModificar.getDescripcionGeneral());
        donacionesHechas.add(donacion);
        return donacion;
    }

    public Donacion eliminarDonacion(UUID idDonacion){
        Donacion donacionAEliminar = buscarDonacionPorId(idDonacion);
        donacionesHechas.remove(donacionAEliminar);
        return donacionAEliminar;
    }

    public Donacion buscarDonacionPorId(UUID idDonacion) {
        return donacionesHechas.stream()
                .filter(donacion -> donacion.getIdDonacion().equals(idDonacion))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La donación no fue encontrada"));
    }

}
