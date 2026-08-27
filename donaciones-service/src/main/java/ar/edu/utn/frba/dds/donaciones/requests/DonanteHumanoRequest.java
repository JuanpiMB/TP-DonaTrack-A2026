package ar.edu.utn.frba.dds.donaciones.requests;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import ar.edu.utn.frba.dds.donaciones.domain.donaciones.Bien;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.requests.DonanteRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
public class DonanteHumanoRequest extends DonanteRequest {
    @NotBlank(message = "El nombre es obligatorio para humanos")
    private String nombre;

    @NotBlank(message = "El genero es obligatorio para humanos")
    private String genero;

    @NotNull(message = "La fecha de nacimiento es obligatoria para humanos")
    private Date fechaNacimiento;

    @NotBlank(message = "La direccion es obligatoria para humanos")
    private String direccion;


    @Override
    public Donante toEntity() {
        Bien bien = new Bien();
        return new Donante(this.nombre, this.genero, this.fechaNacimiento, this.direccion, this.getContacto());
    }
}
