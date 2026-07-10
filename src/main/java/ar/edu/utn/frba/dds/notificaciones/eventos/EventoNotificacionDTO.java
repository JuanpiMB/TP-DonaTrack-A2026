package ar.edu.utn.frba.dds.notificaciones.eventos;

import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventoNotificacionDTO {

    private String claveEvento;

    private DestinatarioNotificacionDTO destinatario;

    private Map<String, String> datosEvento = new HashMap<>();

    public EventoNotificacionDTO(
            String claveEvento,
            DestinatarioNotificacionDTO destinatario
    ) {
        this.claveEvento = claveEvento;
        this.destinatario = destinatario;
        this.datosEvento = new HashMap<>();
    }

    public void agregarDato(String clave, String valor) {
        if (this.datosEvento == null) {
            this.datosEvento = new HashMap<>();
        }

        this.datosEvento.put(clave, valor);
    }
}