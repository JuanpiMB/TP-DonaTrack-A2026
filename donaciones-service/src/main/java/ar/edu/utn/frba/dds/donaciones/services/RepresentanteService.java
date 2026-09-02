package ar.edu.utn.frba.dds.donaciones.services;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import ar.edu.utn.frba.dds.donaciones.domain.necesidades.Necesidad;
import ar.edu.utn.frba.dds.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.dds.donaciones.repositories.RepresentanteRepository;
import ar.edu.utn.frba.dds.donaciones.requests.NecesidadRequest;

import java.sql.Date;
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
        return representanteRepository.buscarPorEntidad(idEntidad).getRepresentantes();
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

        Representante representante = this.buscarRepresentantePorId(idRepresentante);

        representante.setNombre(request.nombre());
        representante.setGenero(request.genero());
        representante.setFechaDeNacimiento(request.fechaNacimiento());
        representante.setDireccion(request.direccion());
        representante.setDocumentos(request.documentos());
        representante.setMedioContacto(request.contacto());

        return representanteRepository.save(representante);
    }

    public Representante eliminarRepresentante(UUID idEntidad, UUID idRepresentante){
        if(idRepresentante == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la necesidad debe ser mayor a 0");
        }

        Representante representanteAEliminar = this.buscarRepresentantePorId(idRepresentante);

        representanteRepository.deleteById(idRepresentante);

        return representanteAEliminar;
    }

    private Representante buscarRepresentantePorId(UUID id){
        return representanteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La necesidad no fue encontrada"));
    }

    public void validarRepresentanteBody(RepresentanteRequest request) {
        if (request.fechaNacimiento() instanceof Date) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de nacimiento debe ser de tipo Date");
        }
    }
}
