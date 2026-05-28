package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import lombok.Data;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoublePredicate;

@Repository
@Data
public class DonacionRepository {
    @NonNull List<Donacion> donacionesHechas = new ArrayList<>();

    public List<Donacion> obtenerDonaciones(){
        return donacionesHechas;
    }

    public Donacion guardarDonacion (Donacion donacion){
        validarDonacion(donacion);
        donacionesHechas.add(donacion);
        return donacion;
    }

    public Donacion modificarDonacion (Donacion donacion){
        validarDonacion(donacion);
        Donacion donacionAModificar = buscarPorIdYEliminar(donacion.getIdDonacion());

        if(donacionAModificar == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La donación no fue encontrada");
        }

        donacion.setHistorialEstados(donacionAModificar.getHistorialEstados());
        donacion.setEstado(donacionAModificar.getEstado());
        donacion.setDescripcionGeneral(donacionAModificar.getDescripcionGeneral());
        donacionesHechas.add(donacion);
        return donacion;
    }

    public Donacion eliminarDonacion(Long idDonacion){
        if(!(idDonacion instanceof Long)){
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "El id de la donacion es invalido");
        }
        Donacion donacion = buscarPorIdYEliminar(idDonacion);
        return donacion;
    }

    public void validarDonacion(Donacion donacion) {
        if (!(donacion instanceof Donacion)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "La donación es inválida");
        }
    }

    public Donacion buscarPorId(Long idDonacion){
        for(int i = 0; i < donacionesHechas.size(); i++){
            var donacionAModificar = donacionesHechas.get(i);
            if(donacionAModificar.getIdDonacion() == idDonacion)
                return donacionAModificar;
        }
        return null;
    }

    public Donacion buscarPorIdYEliminar(Long idDonacion){
        for(int i = 0; i < donacionesHechas.size(); i++){
            var donacionAModificar = donacionesHechas.get(i);
            if(donacionAModificar.getIdDonacion() == idDonacion)
                return donacionAModificar;
        }
        return null;
    }

}
