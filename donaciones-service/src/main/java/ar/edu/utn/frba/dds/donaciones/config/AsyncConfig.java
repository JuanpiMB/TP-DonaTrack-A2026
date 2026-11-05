package ar.edu.utn.frba.dds.donaciones.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class AsyncConfig {

  public static final String IMPORTACION_EXECUTOR = "importacionExecutor";

  @Bean(name = IMPORTACION_EXECUTOR)
  public ThreadPoolTaskExecutor importacionExecutor(
      @Value("${importacion.executor.core-pool-size}") int corePoolSize,
      @Value("${importacion.executor.max-pool-size}") int maxPoolSize,
      @Value("${importacion.executor.queue-capacity}") int queueCapacity) {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(corePoolSize);
    executor.setMaxPoolSize(maxPoolSize);
    executor.setQueueCapacity(queueCapacity);
    executor.setThreadNamePrefix("importacion-");
    executor.initialize();
    return executor;
  }
}
