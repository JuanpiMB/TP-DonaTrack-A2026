package ar.edu.utn.frba.dds.logistica.services;

import ar.edu.utn.frba.dds.logistica.domain.camion.Camion;
import ar.edu.utn.frba.dds.logistica.domain.camion.DispositivoGPS;
import ar.edu.utn.frba.dds.logistica.repositories.CamionRepository;
import ar.edu.utn.frba.dds.logistica.repositories.DispositivoGPSRepository;
import ar.edu.utn.frba.dds.logistica.requests.DispositivoGPSRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MonitoreoGPSService {
    private final DispositivoGPSRepository dispositivoGPSRepository;
    private final CamionRepository camionRepository;

    public MonitoreoGPSService (DispositivoGPSRepository dispositivoGPSRepository, CamionRepository camionRepository){
        this.dispositivoGPSRepository = dispositivoGPSRepository;
        this.camionRepository = camionRepository;
    }

    public List<DispositivoGPS> obtenerDispositivosGPS(){
        return dispositivoGPSRepository.obtenerDispositivosGPS();
    }

    public List<Camion> obtenerCamionesConGPS(){
        List<Long> idsCamiones = dispositivoGPSRepository.obtenerIDsCamionesConGPS();

        return idsCamiones.stream()
                .map(idCamion -> camionRepository.buscarCamionPorId(idCamion))
                .toList();
    }

    public DispositivoGPS obtenerDispositivoGPS(Long idDispositivo){
        return dispositivoGPSRepository.buscarDispositivoGPSPorId(idDispositivo);
    }

    public DispositivoGPS crearDispositivoGPS (DispositivoGPSRequest request){
        validarRequestCreacion(request);

        if (dispositivoGPSRepository.existeDispositivoConId(request.idDispositivoGPS())){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ya existe un dispositivo con este ID"
            );
        }

        DispositivoGPS dispositivoGPS = new DispositivoGPS(
                request.idDispositivoGPS(),
                request.idCamion(),
                null,
                null,
                null,
                null,
                false
        );

        return dispositivoGPSRepository.guardarDispositivo(dispositivoGPS);
    }
    
    public DispositivoGPS modificarDispositivoGPS(Long id, DispositivoGPSRequest request){
        validarIdDispositivo(id);

        if (!id.equals(request.idDispositivoGPS())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El id del path no coincide con el id del dispositivo en el body"
            );
        }

        validarRequestModificacion(id, request);

        DispositivoGPS dispositivoExistente = dispositivoGPSRepository.buscarDispositivoGPSPorId(id);

        DispositivoGPS dispositivoGPSModificado = new DispositivoGPS(
                dispositivoExistente.getIdDispositivo(),
                request.idCamion(),
                dispositivoExistente.getLatitud(),
                dispositivoExistente.getLongitud(),
                dispositivoExistente.getVelocidadKmh(),
                dispositivoExistente.getTimestamp(),
                dispositivoExistente.isSenialActiva()
        );

        return dispositivoGPSRepository.modificarDispositivo(dispositivoGPSModificado);
    }

    public DispositivoGPS eliminarDispositivoGPS(Long idDispositivo){
        validarIdDispositivo(idDispositivo);
        return dispositivoGPSRepository.eliminarDispositivoGPS(idDispositivo);
    }

    private void validarRequestCreacion(DispositivoGPSRequest request) {
        validarIdDispositivo(request.idDispositivoGPS());
        validarIdCamionSiExiste(request.idCamion());
        validarCamionSinOtroDispositivo(request.idCamion(), null);
    }

    private void validarRequestModificacion(Long id, DispositivoGPSRequest request) {
        validarIdCamionSiExiste(request.idCamion());
        validarCamionSinOtroDispositivo(request.idCamion(), id);
    }

    private void validarIdCamionSiExiste(Long idCamion) {
        if (idCamion == null) {
            return;
        }

        if (idCamion <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El id del camion debe ser mayor a 0"
            );
        }

        camionRepository.buscarCamionPorId(idCamion);
    }

    private void validarIdDispositivo(Long idDispositivo) {
        if (idDispositivo == null || idDispositivo <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID de dispositivo es obligatorio y mayor a 0"
            );
        }
    }

    private void validarCamionSinOtroDispositivo(Long idCamion, Long idDispositivoAIgnorar) {
        if (idCamion == null) {
            return;
        }

        if (dispositivoGPSRepository.existeDispositivoAsignadoACamion(idCamion, idDispositivoAIgnorar)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El camion ya tiene otro dispositivo GPS asignado"
            );
        }
    }
}