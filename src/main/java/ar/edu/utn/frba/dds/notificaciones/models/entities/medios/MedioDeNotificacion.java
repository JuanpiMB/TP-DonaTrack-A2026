package ar.edu.utn.frba.dds.notificaciones.models.entities.medios;

import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;

public interface MedioDeNotificacion {
    void notificar(Donante donante, String mensaje);
    //SAQUE EL DEFAULT PORQUE SI LO DEJO SE ESTA DICIENDO QUE TODOS LOS MEDIOS NOTIFICAN IGUAL Y JUSTAMENTE NO ES ASI
}
