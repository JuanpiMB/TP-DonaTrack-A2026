package ar.edu.utn.frba.dds.donaciones.domain.contactos;

import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoContacto;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
public class Contacto {
    private String contacto;
    private final TipoContacto tipo;
}
