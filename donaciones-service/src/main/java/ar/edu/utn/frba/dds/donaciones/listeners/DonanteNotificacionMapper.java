package ar.edu.utn.frba.dds.donaciones.listeners;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.domain.enums.TipoDonante;

final class DonanteNotificacionMapper {

    private DonanteNotificacionMapper() {
    }

    static DestinatarioNotificacionDTO destinatarioDe(Donante donante) {
        Contacto contactoPreferido = donante.getPerfilDeContacto().getContactoPredeterminado();
        String valor = contactoPreferido.getContacto();
        TipoContacto tipo = contactoPreferido.getTipo();

        return new DestinatarioNotificacionDTO(
                donante.getId(),
                nombreDe(donante),
                tipo == TipoContacto.EMAIL ? valor : null,
                tipo == TipoContacto.SMS ? valor : null,
                tipo == TipoContacto.WHATSAPP ? valor : null,
                tipo.name()
        );
    }

    static String nombreDe(Donante donante) {
        return donante.getTipo() == TipoDonante.JURIDICO
                ? donante.getRazonSocial()
                : donante.getNombre();
    }
}
