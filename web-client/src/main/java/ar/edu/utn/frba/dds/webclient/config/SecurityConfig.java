package ar.edu.utn.frba.dds.webclient.config;

import ar.edu.utn.frba.dds.webclient.providers.CustomAuthProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

  private final CustomAuthProvider customAuthProvider;

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .authenticationProvider(customAuthProvider)
        .authorizeHttpRequests(pedidos -> pedidos
            .requestMatchers("/", "/galeria", "/donacion-publica", "/legal/**",
                "/interno/estilos", "/ingresar", "/registro", "/error").permitAll()
            .requestMatchers("/css/**", "/fonts/**", "/icons/**", "/img/**").permitAll()
            .anyRequest().authenticated())
        .formLogin(ingreso -> ingreso
            .loginPage("/ingresar")
            .usernameParameter("correo")
            .passwordParameter("clave")
            .successHandler(new IngresoExitosoHandler())
            .failureUrl("/ingresar?error")
            .permitAll())
        .logout(salida -> salida
            .logoutUrl("/salir")
            .logoutSuccessUrl("/ingresar")
            .permitAll());
    return http.build();
  }
}
