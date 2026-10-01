package ar.edu.utn.frba.dds.donaciones.pubs;
import ar.edu.utn.frba.dds.common.eventos.DonacionRegistradaEventoDTO;

public interface PublicadorDonacionRegistradaParaIncentivos {
    void publicar(DonacionRegistradaEventoDTO evento);
}
