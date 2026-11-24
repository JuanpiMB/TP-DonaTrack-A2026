package ar.edu.utn.frba.dds.donaciones.requests;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.donaciones.domain.enums.Organizacion;
import java.time.LocalDate;

public record DonantePerfilRequest(
    String nombre,
    String genero,
    LocalDate fechaDeNacimiento,
    String direccion,
    String razonSocial,
    Organizacion tipoOrganizacion,
    String rubro,
    String telefono,
    String whatsapp,
    TipoContacto medioPredeterminado) {
}
