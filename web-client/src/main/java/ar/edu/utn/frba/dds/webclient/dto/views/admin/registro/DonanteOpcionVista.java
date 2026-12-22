package ar.edu.utn.frba.dds.webclient.dto.views.admin.registro;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DonanteOpcionVista {
    private UUID id;
    private String nombre;
    private String detalle;
}
