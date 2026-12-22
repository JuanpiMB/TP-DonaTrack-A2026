package ar.edu.utn.frba.dds.webclient.dto.views.donante;

import java.util.List;

public record RecorridoDonacionVista(
    String entidad,
    String direccion,
    Double latitud,
    Double longitud,
    Double depositoLatitud,
    Double depositoLongitud,
    String fecha,
    String fechaIso,
    String demora,
    List<Foto> fotos) {

  public record Foto(String url, String alt) {
  }
}
