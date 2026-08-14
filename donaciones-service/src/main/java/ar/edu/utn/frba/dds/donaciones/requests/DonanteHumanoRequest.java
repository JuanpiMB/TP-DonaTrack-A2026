package ar.edu.utn.frba.dds.donaciones.requests;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteRequest;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class DonanteHumanoRequest extends DonanteRequest {
    @NotBlank(message = "El nombre es obligatorio para humanos")
    private String nombre;

    @Override
    public Donante toEntity() {
        return new Donante(this.nombre, this.getContacto(), this.getIdDonante());
    }
}
