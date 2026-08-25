package ar.edu.utn.frba.dds.donaciones.pubs;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;

public interface PublicadorDonacionAsignada {
    void publicar(DonacionAsignadaEventoDTO evento);
}
