package ar.edu.utn.frba.dds.webclient.config;

import ar.edu.utn.frba.dds.webclient.providers.CustomAuthProvider;
import ar.edu.utn.frba.dds.webclient.ratelimit.RateLimitFilter;
import ar.edu.utn.frba.dds.webclient.ratelimit.RateLimitProperties;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestRedirectFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

  @Bean
  public AuthenticationManager authManager(HttpSecurity http, CustomAuthProvider provider)
      throws Exception {
    return http.getSharedObject(AuthenticationManagerBuilder.class)
        .authenticationProvider(provider)
        .build();
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                 IngresoGoogleHandler ingresoGoogle,
                                                 RateLimitProperties limites)
      throws Exception {
    http
        .addFilterBefore(new RateLimitFilter(limites),
            OAuth2AuthorizationRequestRedirectFilter.class)
        .authorizeHttpRequests(pedidos -> pedidos
            .requestMatchers(EndpointRequest.to("health", "prometheus")).permitAll()
            .requestMatchers("/", "/galeria", "/catalogo", "/ayuda", "/legal/**",
                "/login", "/registro", "/recuperar-clave", "/restablecer-clave",
                "/error").permitAll()
            .requestMatchers("/css/**", "/fonts/**", "/icons/**", "/img/**", "/js/**",
                "/webjars/**", "/favicon.ico").permitAll()
            .anyRequest().authenticated())
        .exceptionHandling(errores -> errores
            .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login?restringido")))
        .formLogin(ingreso -> ingreso
            .loginPage("/login")
            .usernameParameter("correo")
            .passwordParameter("clave")
            .successHandler(new IngresoExitosoHandler())
            .failureHandler(new IngresoFallidoHandler())
            .permitAll())
        .oauth2Login(google -> google
            .loginPage("/login")
            .successHandler(ingresoGoogle)
            .failureUrl("/login?google-error"))
        .logout(salida -> salida
            .logoutUrl("/logout")
            .logoutSuccessUrl("/login?logout")
            .permitAll());
    return http.build();
  }
}
