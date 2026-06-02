package ar.edu.utn.frba.dds.notificaciones.jobs;
import ar.edu.utn.frba.dds.donaciones.domain.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.services.DonanteService;
import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import ar.edu.utn.frba.dds.notificaciones.models.entities.enums.MedioNotificacion;
import ar.edu.utn.frba.dds.notificaciones.services.NotificacionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class DonantesInactivosJob {

    private final DonanteService donanteService;
    private final NotificacionService notificacionService;

    public DonantesInactivosJob(DonanteService donanteService , NotificacionService notificacionService) {
        this.donanteService = donanteService;
        this.notificacionService = notificacionService;
    }
    /*@Scheduled(fixedRate = 60000) */
    @Scheduled(cron = "${asignacion.job.cron:0 0 14 * * *}")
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
                Destinatario destinatario = new Destinatario(donante.getNombre(),donante.getPerfilDeContacto().getContactoPredeterminado());
                notificacionService.procesarYEnviar(
                    destinatario,
                    destinatario.getContactoPreferido().getTipo(),
                        "donante.inactivo",
                    Map.of("nombre", donante.getNombre())
                );
                System.out.println("✉️ Mensaje enviado al donante: " + donante.getNombre());
            }

            System.out.println("🏁 [CRON JOB] Tarea finalizada con éxito.");

        } catch (Exception e) {
            System.err.println("❌ [CRON JOB] Error al procesar donantes inactivos: " + e.getMessage());
        }
    }
}