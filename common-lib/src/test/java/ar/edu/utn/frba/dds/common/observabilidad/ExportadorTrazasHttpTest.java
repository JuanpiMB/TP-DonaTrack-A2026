package ar.edu.utn.frba.dds.common.observabilidad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExportadorTrazasHttpTest {

  @Test
  void conservaLaTrazaYElCodigoDeErrorSinExportarDatosDeLaSolicitud() {
    ExportadorDePrueba destino = new ExportadorDePrueba();
    try (SdkTracerProvider proveedor = proveedor(destino)) {
      Span tramo = proveedor.get("prueba").spanBuilder("http get")
          .setSpanKind(SpanKind.CLIENT)
          .setAttribute("method", "GET")
          .setAttribute("uri", "/donantes/{id}")
          .setAttribute("http.url", "http://donaciones/donantes/dato-ficticio?token=secreto")
          .setAttribute("http.request.header.authorization", "Bearer secreto")
          .startSpan();
      String traceId = tramo.getSpanContext().getTraceId();
      tramo.setStatus(StatusCode.ERROR, "Error para dato-ficticio");
      tramo.recordException(new IllegalStateException("No se pudo obtener dato-ficticio"));
      tramo.end();

      assertEquals(1, destino.tramos.size());
      SpanData exportado = destino.tramos.getFirst();
      assertEquals(traceId, exportado.getTraceId());
      assertEquals("/donantes/{id}", exportado.getAttributes().get(AttributeKey.stringKey("uri")));
      assertEquals(2, exportado.getTotalAttributeCount());
      assertEquals(StatusCode.ERROR, exportado.getStatus().getStatusCode());
      assertEquals("", exportado.getStatus().getDescription());
      assertTrue(exportado.getEvents().isEmpty());
    }
  }

  @Test
  void omiteConsultasDeActuatorYTramosQueNoSonHttp() {
    ExportadorDePrueba destino = new ExportadorDePrueba();
    try (SdkTracerProvider proveedor = proveedor(destino)) {
      proveedor.get("prueba").spanBuilder("health")
          .setSpanKind(SpanKind.SERVER)
          .setAttribute("http.url", "/actuator/health/readiness")
          .startSpan().end();
      proveedor.get("prueba").spanBuilder("tarea programada").startSpan().end();

      assertTrue(destino.tramos.isEmpty());
    }
  }

  private static SdkTracerProvider proveedor(SpanExporter destino) {
    return SdkTracerProvider.builder()
        .addSpanProcessor(SimpleSpanProcessor.create(new ExportadorTrazasHttp(destino)))
        .build();
  }

  private static final class ExportadorDePrueba implements SpanExporter {
    private final List<SpanData> tramos = new ArrayList<>();

    @Override
    public CompletableResultCode export(Collection<SpanData> nuevos) {
      tramos.addAll(nuevos);
      return CompletableResultCode.ofSuccess();
    }

    @Override
    public CompletableResultCode flush() {
      return CompletableResultCode.ofSuccess();
    }

    @Override
    public CompletableResultCode shutdown() {
      return CompletableResultCode.ofSuccess();
    }
  }
}
