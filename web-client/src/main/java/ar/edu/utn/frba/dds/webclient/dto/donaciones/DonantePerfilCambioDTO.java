package ar.edu.utn.frba.dds.webclient.dto.donaciones;

public record DonantePerfilCambioDTO(
    String nombre,
    String genero,
    String fechaDeNacimiento,
    String direccion,
    String razonSocial,
    String tipoOrganizacion,
    String rubro,
    String telefono,
    String whatsapp,
    String medioPredeterminado) {
}
