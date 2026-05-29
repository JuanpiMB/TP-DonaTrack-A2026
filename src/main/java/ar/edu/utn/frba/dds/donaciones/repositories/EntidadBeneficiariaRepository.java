package ar.edu.utn.frba.dds.donaciones.repositories;

import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Donacion;
import ar.edu.utn.frba.dds.donaciones.domain.entidades.EntidadBeneficiaria;
import lombok.Data;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Repository
@Data
public class EntidadBeneficiariaRepository {

    @NonNull private List<EntidadBeneficiaria> entidades = new ArrayList<>();

    public List<EntidadBeneficiaria> obtenerEntidades() {
        return entidades;
    }

    public EntidadBeneficiaria guardarEntidad(EntidadBeneficiaria entidad) {
        entidades.add(entidad);
        return entidad;
    }

    public EntidadBeneficiaria buscarEntidadPorId(Long idDonacion) {
        return entidades.stream()
                .filter(donacion -> donacion.getIdEntidadBeneficiaria().equals(idDonacion))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La entidad beneficiaria no fue encontrada"));
    }

    public EntidadBeneficiaria modificarEntidad (EntidadBeneficiaria entidad){
        EntidadBeneficiaria entidadAModificar = eliminarEntidad(entidad.getIdEntidadBeneficiaria());

        if (entidadAModificar == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La entidad no fue encontrada");
        }

        entidad.setIdEntidadBeneficiaria(entidadAModificar.getIdEntidadBeneficiaria());
        entidad.setDireccion(entidadAModificar.getDireccion());
        entidad.setNecesidades(entidadAModificar.getNecesidades());
        entidad.setRepresentantes(entidadAModificar.getRepresentantes());
        entidad.setRazonSocial(entidadAModificar.getRazonSocial());
        entidad.setCantidadDonacionesTrimestre(entidadAModificar.getCantidadDonacionesTrimestre());
        entidades.add(entidad);
        return entidad;
    }

    public EntidadBeneficiaria eliminarEntidad (Long idEntidad){
        EntidadBeneficiaria entidad = buscarEntidadPorId(idEntidad);
        entidades.remove(entidad);
        return entidad;
    }
}
