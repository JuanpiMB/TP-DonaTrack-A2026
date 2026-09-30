package ar.edu.utn.frba.dds.donaciones.adapters;

import ar.edu.utn.frba.dds.common.eventos.DonacionAsignadaEventoDTO;
import ar.edu.utn.frba.dds.donaciones.pubs.PublicadorDonacionAsignadaParaIncentivos;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class RestPublicadorDonacionAsignadaParaIncentivos implements PublicadorDonacionAsignadaParaIncentivos {

    @Value("${incentivos.base-url:http://localhost:8082}")
    private String incentivosBaseUrl;

    private final ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    public RestPublicadorDonacionAsignadaParaIncentivos(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void publicar(DonacionAsignadaEventoDTO evento) {
        if (evento == null) {
            throw new IllegalArgumentException(
                    "El evento de donación asignada no puede ser null"
            );
        }

        try {
            registrarResultado(evento, enviar(evento));
        } catch (Exception e) {
            System.out.println(
                    "[INCENTIVOS] No se pudo registrar la actividad."
                            + " idDonacion=" + evento.getDonacionId()
                            + ", url=" + urlDe(evento)
                            + ", error=" + e.getClass().getSimpleName()
                            + (e.getMessage() != null ? ": " + e.getMessage() : "")
            );
        }
    }

    private HttpResponse<String> enviar(DonacionAsignadaEventoDTO evento) throws Exception {
        String json = objectMapper.writeValueAsString(evento);

        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create(urlDe(evento)))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .PUT(HttpRequest.BodyPublishers.ofString(json));

        String autorizacion = autorizacionDelPedidoActual();
        if (autorizacion != null) {
            request.header("Authorization", autorizacion);
        }

        return httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String autorizacionDelPedidoActual() {
        RequestAttributes atributos = RequestContextHolder.getRequestAttributes();
        if (atributos instanceof ServletRequestAttributes pedido) {
            return pedido.getRequest().getHeader("Authorization");
        }
        return null;
    }

    private String urlDe(DonacionAsignadaEventoDTO evento) {
        return incentivosBaseUrl
                + "/incentivos/donaciones/"
                + evento.getDonacionId()
                + "/actividad";
    }

    private void registrarResultado(DonacionAsignadaEventoDTO evento, HttpResponse<String> respuesta) {
        int codigo = respuesta.statusCode();

        if (codigo >= 200 && codigo < 300) {
            System.out.println(
                    "[INCENTIVOS] Actividad registrada."
                            + " idDonacion=" + evento.getDonacionId()
                            + ", idDonante=" + evento.getDonanteId()
            );
            return;
        }

        if (codigo >= 400 && codigo < 500) {
            System.out.println(
                    "[INCENTIVOS] Evento rechazado, no se reintenta."
                            + " idDonacion=" + evento.getDonacionId()
                            + ", codigo=" + codigo
                            + ", respuesta=" + respuesta.body()
            );
            return;
        }

        System.out.println(
                "[INCENTIVOS] El servicio respondió con error."
                        + " idDonacion=" + evento.getDonacionId()
                        + ", codigo=" + codigo
                        + ", respuesta=" + respuesta.body()
        );
    }
}
