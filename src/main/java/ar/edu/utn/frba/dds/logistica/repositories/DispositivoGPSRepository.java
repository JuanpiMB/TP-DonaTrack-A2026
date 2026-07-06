package ar.edu.utn.frba.dds.logistica.repositories;

import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.camion.DispositivoGPS;
import lombok.Data;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Repository
@Data

public class DispositivoGPSRepository {
    @NonNull
    List<DispositivoGPS> dispositivosGPS = new ArrayList<>();

    public List<DispositivoGPS> obtenerDispositivosGPS() {
        return dispositivosGPS;
    }

    public List<Long> obtenerIDsCamionesConGPS(){
        return dispositivosGPS.stream()
                .filter(dispositivoGPS -> dispositivoGPS.estaAsociadoACamion())
                .map(dispositivoGPS -> dispositivoGPS.getIdCamion())
                .toList();
    }

    public DispositivoGPS buscarDispositivoGPSPorId (Long idDispositivo){
        return dispositivosGPS.stream()
                .filter(dispositivoGPS -> dispositivoGPS.getIdDispositivo().equals(idDispositivo))
                .findFirst()
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "El dispositivo GPS no fue encontrado"));
    }

    public DispositivoGPS buscarPorIdCamion (Long idCamion){
        return dispositivosGPS.stream()
                .filter(dispositivoGPS -> dispositivoGPS.getIdCamion().equals(idCamion))
                .findFirst()
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "El camion no tiene un dispositivo GPS asociado"));
    }

    public DispositivoGPS guardarDispositivo (DispositivoGPS dispositivo){
        dispositivosGPS.add(dispositivo);
        return dispositivo;
    }

    public DispositivoGPS modificarDispositivo (DispositivoGPS dispositivo){
        DispositivoGPS dispositivoAModificar = buscarDispositivoGPSPorId(dispositivo.getIdDispositivo());
        dispositivosGPS.remove(dispositivoAModificar);
        dispositivosGPS.add(dispositivo);
        return dispositivo;
    }

    public DispositivoGPS eliminarDispositivoGPS (Long idDispositivo){
        DispositivoGPS dispositivoAEliminar = buscarDispositivoGPSPorId(idDispositivo);
        dispositivosGPS.remove(dispositivoAEliminar);
        return dispositivoAEliminar;
    }

    public boolean existeDispositivoConId (Long idDispositivo){
        return dispositivosGPS.stream().anyMatch(dispositivoGPS -> dispositivoGPS.getIdDispositivo().equals(idDispositivo));
    }

    public boolean existeDispositivoAsignadoACamion(Long idCamion, Long idDispositivoAIgnorar) {
        return dispositivosGPS.stream()
                .anyMatch(dispositivo -> idCamion.equals(dispositivo.getIdCamion())
                        && (idDispositivoAIgnorar == null
                        || !dispositivo.getIdDispositivo().equals(idDispositivoAIgnorar)));
    }
}
