package ar.edu.utn.frba.dds.webclient.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class RateLimitFilterTest {

    private RateLimitFilter filtro;

    @BeforeEach
    void setUp() {
        filtro = new RateLimitFilter(new RateLimitProperties(
                new RateLimitProperties.Limite(2, 2),
                new RateLimitProperties.Limite(1, 1),
                new RateLimitProperties.Limite(3, 3)));
    }

    @AfterEach
    void cerrarSesion() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void dejaPasarHastaLaCapacidadYDespuesResponde429() throws Exception {
        assertThat(pedir("GET", "/").getStatus()).isEqualTo(200);
        assertThat(pedir("GET", "/").getStatus()).isEqualTo(200);

        MockHttpServletResponse rechazada = pedir("GET", "/");

        assertThat(rechazada.getStatus()).isEqualTo(429);
        assertThat(rechazada.getHeader("Retry-After")).isNotNull();
    }

    @Test
    void informaLosPedidosRestantes() throws Exception {
        assertThat(pedir("GET", "/").getHeader("X-Rate-Limit-Remaining")).isEqualTo("1");
    }

    @Test
    void noLimitaLosRecursosEstaticos() throws Exception {
        for (int i = 0; i < 10; i++) {
            assertThat(pedir("GET", "/css/estilos.css").getStatus()).isEqualTo(200);
        }
    }

    @Test
    void elLoginTieneSuPropioBalde() throws Exception {
        pedir("GET", "/");
        pedir("GET", "/");

        assertThat(pedir("POST", "/login").getStatus()).isEqualTo(200);
        assertThat(pedir("POST", "/login").getStatus()).isEqualTo(429);
    }

    @Test
    void elSeguimientoTieneSuPropioBaldeParaDonanteYEntidad() throws Exception {
        pedir("GET", "/");
        pedir("GET", "/");

        for (int i = 0; i < 3; i++) {
            assertThat(pedir("GET", "/donante/seguimiento/posiciones").getStatus()).isEqualTo(200);
        }
        assertThat(pedir("GET", "/entidad/seguimiento/posiciones").getStatus()).isEqualTo(429);
    }

    @Test
    void cadaUsuarioLogueadoTieneSuPropioBalde() throws Exception {
        iniciarSesion("ana@mail.com");
        pedir("GET", "/");
        pedir("GET", "/");
        assertThat(pedir("GET", "/").getStatus()).isEqualTo(429);

        iniciarSesion("beto@mail.com");
        assertThat(pedir("GET", "/").getStatus()).isEqualTo(200);
    }

    private void iniciarSesion(String usuario) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(usuario, null, List.of()));
    }

    private MockHttpServletResponse pedir(String metodo, String ruta)
            throws ServletException, IOException {
        MockHttpServletRequest pedido = new MockHttpServletRequest(metodo, ruta);
        MockHttpServletResponse respuesta = new MockHttpServletResponse();
        filtro.doFilter(pedido, respuesta, new MockFilterChain());
        return respuesta;
    }
}