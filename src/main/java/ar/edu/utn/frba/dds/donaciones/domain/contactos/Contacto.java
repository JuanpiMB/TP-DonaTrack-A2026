package ar.edu.utn.frba.dds.donaciones.domain.contactos;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.List;

@Data
public class Contacto {
    @NonNull private String contacto;
    @NonNull private TipoContacto tipo;
}
