package ar.edu.utn.frba.dds.donaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@EnableRabbit
@Configuration
public class RabbitMQConfig {

    @Value("${donatrack.rabbit.exchange}")
    private String exchangeName;

    // ---------- Cambio de estado (lo publica Logística) ----------

    @Value("${donatrack.rabbit.donaciones.estado.queue}")
    private String estadoQueueName;

    @Value("${donatrack.rabbit.donaciones.estado.dlq}")
    private String estadoDeadLetterQueueName;

    @Value("${donatrack.rabbit.donaciones.estado.dlx}")
    private String estadoDeadLetterExchangeName;

    @Value("${donatrack.rabbit.routing.donaciones-estado}")
    private String estadoRoutingKey;

    @Bean
    public TopicExchange donatrackExchange() {
        return ExchangeBuilder
                .topicExchange(exchangeName)
                .durable(true)
                .build();
    }

    @Bean
    public DirectExchange estadoDeadLetterExchange() {
        return ExchangeBuilder
                .directExchange(estadoDeadLetterExchangeName)
                .durable(true)
                .build();
    }

    @Bean
    public Queue estadoQueue() {
        return QueueBuilder
                .durable(estadoQueueName)
                .deadLetterExchange(estadoDeadLetterExchangeName)
                .deadLetterRoutingKey(deadLetterRoutingKey(estadoQueueName))
                .build();
    }

    @Bean
    public Queue estadoDeadLetterQueue() {
        return QueueBuilder
                .durable(estadoDeadLetterQueueName)
                .build();
    }

    @Bean
    public Binding estadoBinding(
            @Qualifier("estadoQueue") Queue estadoQueue,
            @Qualifier("donatrackExchange") TopicExchange donatrackExchange
    ) {
        return BindingBuilder
                .bind(estadoQueue)
                .to(donatrackExchange)
                .with(estadoRoutingKey);
    }

    @Bean
    public Binding estadoDeadLetterBinding(
            @Qualifier("estadoDeadLetterQueue") Queue estadoDeadLetterQueue,
            @Qualifier("estadoDeadLetterExchange") DirectExchange estadoDeadLetterExchange
    ) {
        return BindingBuilder
                .bind(estadoDeadLetterQueue)
                .to(estadoDeadLetterExchange)
                .with(deadLetterRoutingKey(estadoQueueName));
    }

    // ---------- Conversión JSON (la usan el RabbitTemplate y los listeners que arma Spring Boot) ----------

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    private String deadLetterRoutingKey(String queueName) {
        return queueName + ".dlq";
    }
}
