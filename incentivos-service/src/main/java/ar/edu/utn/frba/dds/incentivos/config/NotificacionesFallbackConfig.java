package ar.edu.utn.frba.dds.incentivos.config;

import ar.edu.utn.frba.dds.common.eventos.PublicadorEventosDeNotificacion;
import java.lang.reflect.Proxy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificacionesFallbackConfig {

    @Bean
    @ConditionalOnMissingBean(PublicadorEventosDeNotificacion.class)
    public PublicadorEventosDeNotificacion publicadorEventosDeNotificacionFallback() {

        return (PublicadorEventosDeNotificacion) Proxy.newProxyInstance(
                PublicadorEventosDeNotificacion.class.getClassLoader(),
                new Class<?>[]{PublicadorEventosDeNotificacion.class},
                (proxy, method, args) -> {

                    if (method.getDeclaringClass().equals(Object.class)) {
                        return switch (method.getName()) {
                            case "toString" -> "PublicadorEventosDeNotificacionFallback";
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == args[0];
                            default -> null;
                        };
                    }

                    System.out.println(
                            "[SIN PUBLICADOR] Evento de notificación descartado."
                                    + " metodo=" + method.getName()
                    );

                    return valorPorDefecto(method.getReturnType());
                }
        );
    }

    private Object valorPorDefecto(Class<?> tipoRetorno) {

        if (!tipoRetorno.isPrimitive() || tipoRetorno.equals(void.class)) {
            return null;
        }

        if (tipoRetorno.equals(boolean.class)) {
            return false;
        }

        if (tipoRetorno.equals(char.class)) {
            return '\0';
        }

        if (tipoRetorno.equals(byte.class)) {
            return (byte) 0;
        }

        if (tipoRetorno.equals(short.class)) {
            return (short) 0;
        }

        if (tipoRetorno.equals(int.class)) {
            return 0;
        }

        if (tipoRetorno.equals(long.class)) {
            return 0L;
        }

        if (tipoRetorno.equals(float.class)) {
            return 0F;
        }

        if (tipoRetorno.equals(double.class)) {
            return 0D;
        }

        return null;
    }
}