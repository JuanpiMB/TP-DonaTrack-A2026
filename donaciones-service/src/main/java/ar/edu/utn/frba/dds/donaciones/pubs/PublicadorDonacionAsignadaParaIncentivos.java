package ar.edu.utn.frba.dds.donaciones.pubs;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;

public interface PublicadorDonacionAsignadaParaIncentivos {
    void publicar(DonacionAsignadaEventoDTO evento);
}
