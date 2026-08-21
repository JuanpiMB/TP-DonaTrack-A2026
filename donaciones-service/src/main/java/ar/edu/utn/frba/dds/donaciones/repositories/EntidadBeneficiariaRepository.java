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
import java.util.UUID;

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

    public EntidadBeneficiaria buscarEntidadPorId(UUID idDonacion) {
        return entidades.stream()
                .filter(donacion -> donacion.getId_entidad_beneficiaria().equals(idDonacion))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La entidad beneficiaria no fue encontrada"));
    }

    public EntidadBeneficiaria modificarEntidad(EntidadBeneficiaria datos) {
        EntidadBeneficiaria entidad = buscarEntidadPorId(datos.getId_entidad_beneficiaria());
        entidad.setRazonSocial(datos.getRazonSocial());
        entidad.setDireccion(datos.getDireccion());
        return entidad;
    }

    public EntidadBeneficiaria eliminarEntidad (UUID idEntidad){
        EntidadBeneficiaria entidad = buscarEntidadPorId(idEntidad);
        entidades.remove(entidad);
        return entidad;
    }
}
