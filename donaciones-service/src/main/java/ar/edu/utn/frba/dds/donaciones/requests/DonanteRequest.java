package ar.edu.utn.frba.dds.donaciones.requests;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Documento;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "tipo"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = DonanteHumanoRequest.class, name = "HUMANO"),
        @JsonSubTypes.Type(value = DonanteJuridicoRequest.class, name = "JURIDICO")
})
@Data
public abstract class DonanteRequest {
    @NotNull(message = "El perfil de contacto es obligatorio")
    PerfilDeContacto contacto;
    // Opcional: DNI/CUIT que carga el administrador al registrar a alguien en el depósito
    List<Documento> documentos;
    public abstract Donante toEntity();
}