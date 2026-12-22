package ar.edu.utn.frba.dds.webclient.ratelimit;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

public class RateLimitFilter extends OncePerRequestFilter {

    private static final List<String> RUTAS_EXCLUIDAS = List.of(
            "/css/**", "/fonts/**", "/icons/**", "/img/**", "/js/**", "/webjars/**",
            "/actuator/**");

    private static final List<String> RUTAS_LOGIN = List.of("/oauth2/**", "/login/oauth2/**");

    private static final String RUTA_SEGUIMIENTO = "/*/seguimiento/posiciones";

    private final RateLimitProperties limites;
    private final Map<String, Bucket> baldes = new ConcurrentHashMap<>();
    private final AntPathMatcher matcher = new AntPathMatcher();

    public RateLimitFilter(RateLimitProperties limites) {
        this.limites = limites;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String ruta = rutaDe(request);
        return RUTAS_EXCLUIDAS.stream().anyMatch(patron -> matcher.match(patron, ruta));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Regla regla = elegirRegla(request);
        String clave = regla.nombre() + ":" + identificarCliente(request);
        Bucket balde = baldes.computeIfAbsent(clave, nueva -> crearBalde(regla.limite()));

        ConsumptionProbe consumo = balde.tryConsumeAndReturnRemaining(1);
        if (consumo.isConsumed()) {
            response.setHeader("X-Rate-Limit-Remaining", String.valueOf(consumo.getRemainingTokens()));
            filterChain.doFilter(request, response);
            return;
        }

        long segundos = TimeUnit.NANOSECONDS.toSeconds(consumo.getNanosToWaitForRefill()) + 1;
        response.setHeader("Retry-After", String.valueOf(segundos));
        response.sendError(HttpStatus.TOO_MANY_REQUESTS.value(),
                "Demasiadas solicitudes. Probá de nuevo en " + segundos + " segundos.");
    }

    private Regla elegirRegla(HttpServletRequest request) {
        String ruta = rutaDe(request);
        String metodo = request.getMethod();

        boolean esLogin = ("POST".equals(metodo) && "/login".equals(ruta))
                || RUTAS_LOGIN.stream().anyMatch(patron -> matcher.match(patron, ruta));
        if (esLogin) {
            return new Regla("login", limites.login());
        }
        if ("GET".equals(metodo) && matcher.match(RUTA_SEGUIMIENTO, ruta)) {
            return new Regla("seguimiento", limites.seguimiento());
        }
        return new Regla("general", limites.general());
    }

    private String identificarCliente(HttpServletRequest request) {
        Authentication usuario = SecurityContextHolder.getContext().getAuthentication();
        if (usuario != null && usuario.isAuthenticated()
                && !(usuario instanceof AnonymousAuthenticationToken)) {
            return "usuario:" + usuario.getName();
        }
        return "ip:" + request.getRemoteAddr();
    }

    private Bucket crearBalde(RateLimitProperties.Limite limite) {
        return Bucket.builder()
                .addLimit(banda -> banda.capacity(limite.capacidad())
                        .refillGreedy(limite.porMinuto(), Duration.ofMinutes(1)))
                .build();
    }

    private String rutaDe(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }

    private record Regla(String nombre, RateLimitProperties.Limite limite) {
    }
}