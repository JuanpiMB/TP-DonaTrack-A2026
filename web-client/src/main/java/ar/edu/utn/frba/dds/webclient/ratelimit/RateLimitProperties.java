package ar.edu.utn.frba.dds.webclient.ratelimit;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "rate-limit")
public record RateLimitProperties(
    @NotNull @Valid Limite general,
    @NotNull @Valid Limite login,
    @NotNull @Valid Limite seguimiento) {

    public record Limite(
            @Positive long capacidad,
            @Positive long porMinuto) {

    }
}
