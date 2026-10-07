package ar.edu.utn.frba.dds.webclient.dto.donaciones;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerfilDeContactoDTO {
  private List<ContactoDTO> contactos;
  private ContactoDTO contactoPredeterminado;
}
