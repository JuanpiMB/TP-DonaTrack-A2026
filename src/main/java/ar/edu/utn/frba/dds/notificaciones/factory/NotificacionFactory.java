package ar.edu.utn.frba.dds.notificaciones.factory;

import ar.edu.utn.frba.dds.notificaciones.models.entities.destinatarios.Destinatario;
import java.util.HashMap;
import java.util.Map;

public class NotificacionFactory {
	private static final Map<String, String> templates = new HashMap<>();

	static {
		templates.put(
				"donante.inactivo",
				"¡Hola {{nombre}}! Notamos que no registraste interacciones en los últimos 20 días. ¡Tu colaboración es el motor de la ONG! Sumate con una nueva donación hoy."
		);
		templates.put(
				"donacion.asignada.entidad",
				"Estimados representantes, se les ha asignado una nueva donación correspondiente a: {{donacion}}."
		);
		templates.put(
				"donacion.asignada.donante",
				"¡Buenas noticias {{nombre}}! Tu donación acaba de ser asignada con éxito a la entidad beneficiaria '{{entidad}}'."
		);
		templates.put(
				"mision.cumplida",
				"¡Felicitaciones {{nombre}}! Cumpliste con éxito la misión '{{mision}}'. Seguí así."
		);
		templates.put(
				"categoria.cambiada",
				"¡Espectacular {{nombre}}! Subiste de categoría, ahora eres miembro de nivel: {{categoria}}."
		);
	}


	public static String crearMensaje(String claveEvento, Destinatario destinatario, Map<String, String> datosEvento){
		String template = templates.getOrDefault(
				claveEvento,
				"Tenés una nueva notificación de DonaTrack."
		);
		Map<String, String> variables = new HashMap<>();
		if (datosEvento != null) {
			variables.putAll(datosEvento);
		}
		if (destinatario != null) {
			variables.put("nombre", destinatario.getNombre() != null ? destinatario.getNombre() : "Usuario");
			variables.put("email", destinatario.getEmail());
			variables.put("telefono", destinatario.getTelefono());
			variables.put("whatsapp", destinatario.getWhatsapp());
		}
		return reemplazarVariables(template, variables);
	}

	private static String reemplazarVariables(String template, Map<String, String> variables){
		String mensaje = template;

		for (Map.Entry<String, String> variable : variables.entrySet()) {
			String valorReemplazo = variable.getValue() != null ? variable.getValue() : "";
			mensaje = mensaje.replace("{{" + variable.getKey() + "}}", valorReemplazo);
		}
		return mensaje;
	}
}