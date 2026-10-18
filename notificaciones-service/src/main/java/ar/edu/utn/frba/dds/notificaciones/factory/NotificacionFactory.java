package ar.edu.utn.frba.dds.notificaciones.factory;

import ar.edu.utn.frba.dds.notificaciones.domain.destinatarios.Destinatario;
import java.util.HashMap;
import java.util.Map;

public class NotificacionFactory {

	private static final Map<String, String> templates = new HashMap<>();

	static {
		templates.put(
				"donante.inactivo",
				"Hola {{nombre}}, volvé a donar vida."
		);

		templates.put(
				"donante.bienvenida",
				"¡Bienvenido/a a DonaTrack, {{nombre}}! Ya podés ingresar a la plataforma con tu cuenta."
		);

		templates.put(
				"donante.credenciales",
				"¡Hola {{nombre}}! Te dimos de alta en DonaTrack. Ingresá con tu email y esta contraseña temporal: {{password}}. Te recomendamos cambiarla al iniciar sesión."
		);

		templates.put(
				"clave.recuperacion",
				"Hola {{nombre}}, pediste restablecer tu contraseña de DonaTrack. Elegí una nueva desde este enlace, que vence en {{minutos}} minutos y sirve una sola vez: {{enlace}}. Si no fuiste vos, ignorá este mensaje: tu contraseña sigue siendo la misma."
		);

		templates.put(
				"clave.recuperacion.google",
				"Hola {{nombre}}, pediste restablecer tu contraseña de DonaTrack, pero tu cuenta ingresa con Google y no tiene contraseña propia. Entrá con el botón \"Continuar con Google\". Si no fuiste vos, ignorá este mensaje."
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
				"¡Espectacular {{nombre}}! Subiste de categoría. Ahora sos miembro de nivel: {{categoria}}."
		);

		templates.put(
				"ruta.iniciada.entidad",
				"Hola {{nombre}}, el camión con patente {{nroPatente}} ya está en camino. Podés seguir la entrega en tiempo real acá: {{mapaUrl}}."
		);

		templates.put(
				"ruta.iniciada.donante",
				"Hola {{nombre}}, la donación que realizaste ya forma parte de una ruta iniciada. El camión con patente {{nroPatente}} está en camino. Podés seguir la entrega acá: {{mapaUrl}}."
		);

		templates.put(
				"entrega.exitosa.entidad",
				"Hola {{nombre}}, confirmamos la entrega realizada el {{fecha}} a las {{hora}} por el camión con patente {{nroPatente}}. Comprobante: {{comprobante}}."
		);

		templates.put(
				"entrega.exitosa.donante",
				"¡Genial {{nombre}}! Tu donación fue entregada con éxito a '{{entidad}}' el {{fecha}} a las {{hora}}. Camión: {{nroPatente}}. Comprobante: {{comprobante}}."
		);

		templates.put(
				"entrega.fallida.entidad",
				"Hola {{nombre}}, no pudimos concretar la entrega programada. Motivo: {{motivo}}. Estado actual: {{estado}}."
		);

		templates.put(
				"entrega.fallida.donante",
				"Hola {{nombre}}, la entrega de tu donación a '{{entidad}}' no pudo completarse. Motivo: {{motivo}}. Estado actual: {{estado}}."
		);

		templates.put(
				"entrega.fallida.admin",
				"Atención: la entrega {{entregaId}} hacia '{{entidad}}' falló. Motivo: {{motivo}}. Camión: {{nroPatente}}. Estado actual: {{estado}}. Requiere revisión."
		);
	}

	public static String crearMensaje(
			String claveEvento,
			Destinatario destinatario,
			Map<String, String> datosEvento
	) {
		String template = templates.getOrDefault(
				claveEvento,
				"Tenés una nueva notificación de DonaTrack."
		);

		Map<String, String> variables = new HashMap<>();

		if (destinatario != null) {
			variables.put(
					"nombre",
					valorODefault(destinatario.getNombre(), "Usuario")
			);

			if (destinatario.getContactoPreferido() != null) {
				variables.put(
						"contacto",
						valorODefault(destinatario.getContactoPreferido().getContacto(), "")
				);
			}
		}

		if (datosEvento != null) {
			variables.putAll(datosEvento);
		}

		return reemplazarVariables(template, variables);
	}

	private static String reemplazarVariables(String template, Map<String, String> variables) {
		String mensaje = template;

		for (Map.Entry<String, String> variable : variables.entrySet()) {
			String valorReemplazo = variable.getValue() != null ? variable.getValue() : "";
			mensaje = mensaje.replace("{{" + variable.getKey() + "}}", valorReemplazo);
		}

		return mensaje;
	}

	private static String valorODefault(String valor, String valorDefault) {
		return valor != null && !valor.isBlank() ? valor : valorDefault;
	}
}