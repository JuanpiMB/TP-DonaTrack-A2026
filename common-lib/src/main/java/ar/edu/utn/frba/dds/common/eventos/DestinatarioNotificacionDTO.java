package ar.edu.utn.frba.dds.common.eventos;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DestinatarioNotificacionDTO {

  private UUID id;

  private String nombre;

  private String email;

  private String telefono;

  private String whatsapp;

  private String medioPreferido;
}
