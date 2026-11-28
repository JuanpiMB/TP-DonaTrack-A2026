package ar.edu.utn.frba.dds.logistica.responses;

// aplicadas: pedidos ya resueltos por el planificador. enCurso: todavía sin resultado.
// conError: no se pudieron consultar o aplicar.
// sinRuta: donaciones de los pedidos aplicados que no entraron en ninguna ruta y vuelven a pendiente.
public record ResultadosPlanificacionResponse(int aplicadas, int enCurso, int conError, int sinRuta) {
}
