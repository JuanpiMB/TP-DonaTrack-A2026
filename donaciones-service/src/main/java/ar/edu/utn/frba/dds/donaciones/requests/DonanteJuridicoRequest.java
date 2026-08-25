package ar.edu.utn.frba.dds.donaciones.requests;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Representante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Organizacion;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DonanteJuridicoRequest extends DonanteRequest {
    @NotBlank(message = "La razón social es obligatoria")
    private String razonSocial;

    @NotNull(message = "El tipo de organización es obligatorio")
    private Organizacion tipoOrganizacion;

    @NotBlank(message = "El rubro es obligatorio")
    private String rubro;

    @NotNull(message = "Los representantes son obligatorios")
    private List<Representante> representantes;


    @Override
    public Donante toEntity() {
        return new Donante(this.razonSocial, this.tipoOrganizacion, this.rubro, this.getContacto(), this.representantes);
    }
}
