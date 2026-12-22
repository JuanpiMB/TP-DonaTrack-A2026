package ar.edu.utn.frba.dds.common.observabilidad;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.common.AttributesBuilder;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.data.DelegatingSpanData;
import io.opentelemetry.sdk.trace.data.EventData;
import io.opentelemetry.sdk.trace.data.LinkData;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.data.StatusData;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import java.util.Collection;
import java.util.List;
import java.util.Set;

final class ExportadorTrazasHttp implements SpanExporter {

  private static final AttributeKey<String> URL = AttributeKey.stringKey("http.url");
  private static final Set<String> ATRIBUTOS_HTTP = Set.of(
      "method", "uri", "status", "outcome", "client.name", "exception");

  private final SpanExporter exportador;

  ExportadorTrazasHttp(SpanExporter exportador) {
    this.exportador = exportador;
  }

  @Override
  public CompletableResultCode export(Collection<SpanData> tramos) {
    List<SpanData> tramosHttp = tramos.stream()
        .filter(ExportadorTrazasHttp::esHttpDeAplicacion)
        .<SpanData>map(TramoHttp::new)
        .toList();
    return tramosHttp.isEmpty() ? CompletableResultCode.ofSuccess() : exportador.export(tramosHttp);
  }

  private static boolean esHttpDeAplicacion(SpanData tramo) {
    String url = tramo.getAttributes().get(URL);
    return (tramo.getKind() == SpanKind.SERVER || tramo.getKind() == SpanKind.CLIENT)
        && url != null && !url.equals("/actuator") && !url.startsWith("/actuator/");
  }

  @Override
  public CompletableResultCode flush() {
    return exportador.flush();
  }

  @Override
  public CompletableResultCode shutdown() {
    return exportador.shutdown();
  }

  private static final class TramoHttp extends DelegatingSpanData {

    private final Attributes atributos;

    TramoHttp(SpanData tramo) {
      super(tramo);
      AttributesBuilder permitidos = Attributes.builder();
      tramo.getAttributes().forEach((clave, valor) -> {
        if (ATRIBUTOS_HTTP.contains(clave.getKey())) {
          copiarAtributo(permitidos, clave, valor);
        }
      });
      this.atributos = permitidos.build();
    }

    @SuppressWarnings("unchecked")
    private static <T> void copiarAtributo(AttributesBuilder atributos, AttributeKey<T> clave,
                                           Object valor) {
      atributos.put(clave, (T) valor);
    }

    @Override
    public Attributes getAttributes() {
      return atributos;
    }

    @Override
    public int getTotalAttributeCount() {
      return atributos.size();
    }

    @Override
    public List<EventData> getEvents() {
      return List.of();
    }

    @Override
    public int getTotalRecordedEvents() {
      return 0;
    }

    @Override
    public List<LinkData> getLinks() {
      return List.of();
    }

    @Override
    public int getTotalRecordedLinks() {
      return 0;
    }

    @Override
    public StatusData getStatus() {
      return StatusData.create(super.getStatus().getStatusCode(), "");
    }
  }
}
