package ar.edu.utn.frba.dds.donaciones.jobs;

import ar.edu.utn.frba.dds.common.enums.TipoContacto;
import ar.edu.utn.frba.dds.common.eventos.DestinatarioNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.EventoNotificacionDTO;
import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import ar.edu.utn.frba.dds.donaciones.domain.contactos.Contacto;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.services.DonanteService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DonantesInactivosJob {

    private final DonanteService donanteService;
    private final PublicadorEventosDeNotificacion publicadorEventos;

    public DonantesInactivosJob(
            DonanteService donanteService,
            PublicadorEventosDeNotificacion publicadorEventos
    ) {
        this.donanteService = donanteService;
        this.publicadorEventos = publicadorEventos;
    }

    //@Scheduled(fixedRate = 60000)
    @Scheduled(cron = "${donantes.inactivos.job.cron:0 0 14 * * *}")
    public void procesarDonantesInactivos() {
        System.out.println("⏰ [CRON JOB] Iniciando búsqueda de donantes inactivos...");
        try {

            List<Donante> inactivos = donanteService.obtenerDonantesInactivos();

            if (inactivos.isEmpty()) {
                System.out.println("✅ [CRON JOB] No hay donantes inactivos para notificar hoy.");
                return;
            }

            System.out.println("🔍 [CRON JOB] Se encontraron " + inactivos.size() + " donantes inactivos. Enviando mensajes...");

            for (Donante donante : inactivos) {
                try {
                    EventoNotificacionDTO evento = new EventoNotificacionDTO(
                            "donante.inactivo",
                            destinatarioDeDonante(donante)
                    );
                    evento.agregarDato("nombre", donante.getNombre());

                    publicadorEventos.publicarEventoDeDonaciones("donante.inactivo", evento);

                    // Se marca después de publicar: si la publicación falla, se reintenta en la próxima corrida
                    donanteService.marcarInactividadNotificada(donante);

                    System.out.println("✉️ Evento de inactividad publicado para el donante: " + donante.getNombre());
                } catch (Exception e) {
                    System.err.println("❌ [CRON JOB] No se pudo notificar la inactividad del donante "
                            + donante.getId() + ": " + e.getMessage());
                }
            }

            System.out.println("🏁 [CRON JOB] Tarea finalizada con éxito.");

        } catch (Exception e) {
            System.err.println("❌ [CRON JOB] Error al procesar donantes inactivos: " + e.getMessage());
        }
    }

    private DestinatarioNotificacionDTO destinatarioDeDonante(Donante donante) {
        Contacto contactoPreferido = donante.getPerfilDeContacto().getContactoPredeterminado();
        String valor = contactoPreferido.getContacto();
        TipoContacto tipo = contactoPreferido.getTipo();

        return new DestinatarioNotificacionDTO(
                donante.getId(),
                donante.getNombre(),
                tipo == TipoContacto.EMAIL ? valor : null,
                tipo == TipoContacto.SMS ? valor : null,
                tipo == TipoContacto.WHATSAPP ? valor : null,
                tipo.name()
        );
    }
}
