package ar.edu.utn.frba.dds.webclient.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new ClaveTemporalInterceptor())
        .excludePathPatterns(ClaveTemporalInterceptor.PAGINA, "/error",
            "/css/**", "/fonts/**", "/icons/**", "/img/**", "/js/**");
  }
}
