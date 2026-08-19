package ar.edu.utn.frba.dds.donaciones.domain.donantes;

import ar.edu.utn.frba.dds.donaciones.domain.contactos.PerfilDeContacto;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Date;

@Data
public class Representante {
    @NonNull private String nombre;
    private String genero;
    @NonNull private Date fechaDeNacimiento;
    @NonNull private String DNI;
    private String direccion;
    private PerfilDeContacto medioContacto;
}



