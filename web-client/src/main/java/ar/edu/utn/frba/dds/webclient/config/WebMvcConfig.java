package ar.edu.utn.frba.dds.webclient.config;

import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

  private final CategoriaDonanteInterceptor categoriaDonanteInterceptor;
  
  @Bean
  public LocaleResolver localeResolver() {
    return new FixedLocaleResolver(Locale.forLanguageTag("es-AR"));
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new ClaveTemporalInterceptor())
        .excludePathPatterns(ClaveTemporalInterceptor.PAGINA, "/error",
            "/css/**", "/fonts/**", "/icons/**", "/img/**", "/js/**");
    registry.addInterceptor(categoriaDonanteInterceptor)
        .addPathPatterns("/donante/**");
  }
}
