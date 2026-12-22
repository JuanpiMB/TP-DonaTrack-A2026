package ar.edu.utn.frba.dds.autenticacion.config;

import ar.edu.utn.frba.dds.common.seguridad.JwtAuthenticationFilter;
import ar.edu.utn.frba.dds.common.seguridad.NoAutenticadoEntryPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                 @Value("${jwt.secret}") String secreto)
      throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(pedidos -> pedidos
            .requestMatchers(EndpointRequest.to("health", "prometheus")).permitAll()
            .requestMatchers("/auth", "/auth/refresh", "/auth/registro", "/auth/google",
                "/auth/google/registro", "/auth/clave/recuperacion",
                "/auth/clave/restablecimiento", "/error").permitAll()
            .anyRequest().authenticated())
        .exceptionHandling(errores -> errores.authenticationEntryPoint(new NoAutenticadoEntryPoint()))
        .addFilterBefore(new JwtAuthenticationFilter(secreto),
            UsernamePasswordAuthenticationFilter.class);
    return http.build();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
