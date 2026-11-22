package ar.edu.utn.frba.dds.common.observabilidad;

import io.opentelemetry.sdk.trace.export.SpanExporter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.actuate.autoconfigure.tracing.SpanExporters;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "management.tracing.enabled", havingValue = "true")
public class ConfiguracionTrazas {

  @Bean
  SpanExporters exportadoresTrazas(ObjectProvider<SpanExporter> exportadores) {
    return SpanExporters.of(exportadores.orderedStream().map(ExportadorTrazasHttp::new).toList());
  }
}
