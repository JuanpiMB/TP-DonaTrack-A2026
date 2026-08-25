package ar.edu.utn.frba.dds.donaciones.pubs;

import ar.edu.utn.frba.dds.common.eventos.DonacionParaLogisticaEventoDTO;

public interface PublicadorDonacionParaLogistica {
    void publicar(DonacionParaLogisticaEventoDTO evento);
}

