package ar.edu.utn.frba.dds.donaciones.requests;


import ar.edu.utn.frba.dds.donaciones.domain.categoriaDonacion.Subcategoria;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.BienPedido;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Documento;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Periodo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = false)
public record RepresentanteRequest(
        @NotBlank(message = "El nombre del representante es obligatorio") String nombre,
        @NotBlank(message="El genero del representante es obligatorio") String genero,
        @NotNull(message="La fecha de nacimiento no puede ser nula") Date fechaNacimiento,
        @NotBlank(message="La direccion del representante es obligatoria") String direccion,
        @NotNull(message="El representante tiene que tener como minimo un documento asociado") Set<Documento> documentos,
        @NotNull(message = "El medio de contacto del representante es obligatorio") PerfilDeContacto contacto
        ) {

}
