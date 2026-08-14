package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.requests.EntidadBeneficiariaRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class EntidadBeneficiariaService {

    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;

    public EntidadBeneficiariaService(EntidadBeneficiariaRepository entidadBeneficiariaRepository) {
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    }

    public List<EntidadBeneficiaria> obtenerEntidades() { return entidadBeneficiariaRepository.obtenerEntidades(); }

    public EntidadBeneficiaria obtenerEntidad(Long id) {
        validarId(id);
        return entidadBeneficiariaRepository.buscarEntidadPorId(id);
    }

    public EntidadBeneficiaria crearEntidad(EntidadBeneficiariaRequest request) {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria(request.idEntidadBeneficiaria(), request.razonSocial(), request.direccion(), new ArrayList<>(), new ArrayList<>() );
        return entidadBeneficiariaRepository.guardarEntidad(entidad);
    }

    public EntidadBeneficiaria modificarEntidad(Long id, EntidadBeneficiariaRequest request){
        this.validarId(id);
        EntidadBeneficiaria entidad = new EntidadBeneficiaria(request.idEntidadBeneficiaria(), request.razonSocial(), request.direccion(), new ArrayList<>(), new ArrayList<>() );
        entidad.setIdEntidadBeneficiaria(id);
        return entidadBeneficiariaRepository.modificarEntidad(entidad);
    }

    public void eliminarEntidad(Long id) {
        validarId(id);
        entidadBeneficiariaRepository.eliminarEntidad(id);
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la entidad debe ser mayor a cero");
        }
    }

}
