package ar.edu.utn.frba.dds.logistica.domain.donacion;

import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import dev.morphia.annotations.Embedded;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Copia persistible del destinatario: Morphia solo mapea clases anotadas y el DTO de common-lib no lo está
@Data
@NoArgsConstructor
@AllArgsConstructor
@Embedded
public class ContactoNotificacion {
    private UUID id;
    private String nombre;
    private String email;
    private String telefono;
    private String whatsapp;
    private String medioPreferido;

    public static ContactoNotificacion desde(DestinatarioNotificacionDTO destinatario) {
        if (destinatario == null) {
            return null;
        }
        return new ContactoNotificacion(
                destinatario.getId(),
                destinatario.getNombre(),
                destinatario.getEmail(),
                destinatario.getTelefono(),
                destinatario.getWhatsapp(),
                destinatario.getMedioPreferido());
    }

    public DestinatarioNotificacionDTO aDestinatario() {
        return new DestinatarioNotificacionDTO(id, nombre, email, telefono, whatsapp, medioPreferido);
    }
}
