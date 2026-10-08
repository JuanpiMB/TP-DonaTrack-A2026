package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.dds.donaciones.requests.EntidadBeneficiariaRequest;
import ar.edu.utn.frba.dds.donaciones.services.ports.Geocodificador;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class EntidadBeneficiariaService {

    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final Geocodificador geocodificador;

    public EntidadBeneficiariaService(EntidadBeneficiariaRepository entidadBeneficiariaRepository,
                                      Geocodificador geocodificador) {
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.geocodificador = geocodificador;
    }

    public List<EntidadBeneficiaria> obtenerEntidades() {
        return entidadBeneficiariaRepository.findAll();
    }

    public EntidadBeneficiaria obtenerEntidad(UUID id) {
        validarId(id);
        return entidadBeneficiariaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La entidad beneficiaria no fue encontrada"));
    }

    public EntidadBeneficiaria crearEntidad(EntidadBeneficiariaRequest request) {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria(request.razonSocial(), request.direccion(), new ArrayList<>());
        geocodificador.geocodificar(request.direccion()).ifPresent(coordenadas -> {
            entidad.setLatitud(coordenadas.latitud());
            entidad.setLongitud(coordenadas.longitud());
        });
        return entidadBeneficiariaRepository.save(entidad);
    }


    /*public EntidadBeneficiaria modificarEntidad(UUID id, EntidadBeneficiariaRequest request){
        this.validarId(id);

        return entidadBeneficiariaRepository.(entidad);
    }*/

    public void eliminarEntidad(UUID id) {
        validarId(id);
        entidadBeneficiariaRepository.delete(obtenerEntidad(id));
    }

    private void validarId(UUID id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la entidad debe ser mayor a cero");
        }
    }

}
