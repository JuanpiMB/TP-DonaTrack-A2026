package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.RepresentanteRepository;
import ar.edu.utn.frba.dds.donaciones.requests.NecesidadRequest;

import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import ar.edu.utn.frba.dds.donaciones.requests.RepresentanteRequest;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RepresentanteService {
    private RepresentanteRepository representanteRepository;
    private EntidadBeneficiariaService entidadBeneficiariaService;

    public RepresentanteService(RepresentanteRepository representanteRepository, EntidadBeneficiariaService entidadBeneficiariaService){
        this.representanteRepository = representanteRepository;
        this.entidadBeneficiariaService = entidadBeneficiariaService;
    }

    public List<Representante> obtenerRepresentantes(UUID idEntidad){
        EntidadBeneficiaria entidad = entidadBeneficiariaService.obtenerEntidad(idEntidad);
        return entidad.getRepresentantes();
    }

    @Transactional
    public Representante añadirRepresentante(UUID idEntidad, RepresentanteRequest request){
        this.validarRepresentanteBody(request);
        EntidadBeneficiaria entidadEncontrada = entidadBeneficiariaService.obtenerEntidad(idEntidad);
        if (entidadEncontrada == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe una entidad con ese ID");
        }
        Representante representante = new Representante(request.nombre(), request.genero(), request.fechaNacimiento(), request.direccion(), request.documentos(), request.contacto());
        entidadEncontrada.agregarRepresentate(representante);
        return representanteRepository.save(representante);
    }

    @Transactional
    public Representante modificarRepresentante(UUID idEntidad, UUID idRepresentante, RepresentanteRequest request){
        this.validarRepresentanteBody(request);

        EntidadBeneficiaria entidad = entidadBeneficiariaService.obtenerEntidad(idEntidad);
        Representante representante = this.buscarRepresentanteDeEntidad(entidad, idRepresentante);

        representante.setNombre(request.nombre());
        representante.setGenero(request.genero());
        representante.setFechaDeNacimiento(request.fechaNacimiento());
        representante.setDireccion(request.direccion());
        representante.setDocumentos(request.documentos());
        representante.setMedioContacto(request.contacto());

        return representanteRepository.save(representante);
    }

    @Transactional
    public Representante eliminarRepresentante(UUID idEntidad, UUID idRepresentante){
        if(idRepresentante == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del representante es obligatorio");
        }

        EntidadBeneficiaria entidad = entidadBeneficiariaService.obtenerEntidad(idEntidad);
        Representante representanteAEliminar = this.buscarRepresentanteDeEntidad(entidad, idRepresentante);

        entidad.eliminarRepresentante(representanteAEliminar);
        representanteRepository.delete(representanteAEliminar);

        return representanteAEliminar;
    }

    private Representante buscarRepresentanteDeEntidad(EntidadBeneficiaria entidad, UUID idRepresentante){
        return entidad.getRepresentantes().stream()
                .filter(representante -> representante.getId_representante().equals(idRepresentante))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "El representante no pertenece a esta entidad"));
    }

    public void validarRepresentanteBody(RepresentanteRequest request) {
        if (request.fechaNacimiento() != null && request.fechaNacimiento().after(new Date())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de nacimiento no puede ser futura");
        }
    }
}
