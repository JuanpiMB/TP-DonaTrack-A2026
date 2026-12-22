package ar.edu.utn.frba.dds.notificaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@EnableRabbit
@Configuration
public class RabbitMQConfig {

    @Value("${donatrack.rabbit.exchange}")
    private String exchangeName;

    @Value("${donatrack.rabbit.notificaciones.queue}")
    private String notificacionesQueueName;

    @Value("${donatrack.rabbit.notificaciones.dlq}")
    private String notificacionesDeadLetterQueueName;

    @Value("${donatrack.rabbit.notificaciones.dlx}")
    private String notificacionesDeadLetterExchangeName;

    @Value("${donatrack.rabbit.routing.donaciones}")
    private String donacionesRoutingPattern;

    @Value("${donatrack.rabbit.routing.incentivos}")
    private String incentivosRoutingPattern;

    @Value("${donatrack.rabbit.routing.logistica}")
    private String logisticaRoutingPattern;

    @Value("${donatrack.rabbit.routing.autenticacion}")
    private String autenticacionRoutingPattern;

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        return rabbitAdmin;
    }

    /*
    @Bean
    public ApplicationRunner inicializarRabbitAdmin(RabbitAdmin rabbitAdmin) {
        return args -> {
            rabbitAdmin.initialize();
            System.out.println("[RABBITMQ] Exchanges, colas y bindings declarados correctamente.");
        };
    }
    funciona pero dejo el try catch para probar solamente la persistencia de JPA
    */

    //con try catch para probar solamente la persistencia de JPA
    @Bean
    public ApplicationRunner inicializarRabbitAdmin(RabbitAdmin rabbitAdmin) {
        return args -> {
            try {
                rabbitAdmin.initialize();
                System.out.println("[RABBITMQ] Exchanges, colas y bindings declarados correctamente.");
            } catch (Exception e) {
                System.out.println("[RABBITMQ] No se pudo conectar al broker. "
                        + "La app sigue arrancando, pero sin colas/exchanges declarados. tipo="
                        + e.getClass().getSimpleName());
            }
        };
    }

    @Bean
    public TopicExchange donatrackExchange() {
        return ExchangeBuilder
                .topicExchange(exchangeName)
                .durable(true)
                .build();
    }


    @Bean
    public DirectExchange notificacionesDeadLetterExchange() {
        return ExchangeBuilder
                .directExchange(notificacionesDeadLetterExchangeName)
                .durable(true)
                .build();
    }

    @Bean
    public Queue notificacionesQueue() {
        return QueueBuilder
                .durable(notificacionesQueueName)
                .deadLetterExchange(notificacionesDeadLetterExchangeName)
                .deadLetterRoutingKey(deadLetterRoutingKey())
                .build();
    }

    @Bean
    public Queue notificacionesDeadLetterQueue() {
        return QueueBuilder
                .durable(notificacionesDeadLetterQueueName)
                .build();
    }

    @Bean
    public Binding donacionesBinding(
            @Qualifier("notificacionesQueue") Queue notificacionesQueue,
            @Qualifier("donatrackExchange") TopicExchange donatrackExchange
    ) {
        return BindingBuilder
                .bind(notificacionesQueue)
                .to(donatrackExchange)
                .with(donacionesRoutingPattern);
    }

    @Bean
    public Binding incentivosBinding(
            @Qualifier("notificacionesQueue") Queue notificacionesQueue,
            @Qualifier("donatrackExchange") TopicExchange donatrackExchange
    ) {
        return BindingBuilder
                .bind(notificacionesQueue)
                .to(donatrackExchange)
                .with(incentivosRoutingPattern);
    }

    @Bean
    public Binding logisticaBinding(
            @Qualifier("notificacionesQueue") Queue notificacionesQueue,
            @Qualifier("donatrackExchange") TopicExchange donatrackExchange
    ) {
        return BindingBuilder
                .bind(notificacionesQueue)
                .to(donatrackExchange)
                .with(logisticaRoutingPattern);
    }

    @Bean
    public Binding autenticacionBinding(
            @Qualifier("notificacionesQueue") Queue notificacionesQueue,
            @Qualifier("donatrackExchange") TopicExchange donatrackExchange
    ) {
        return BindingBuilder
                .bind(notificacionesQueue)
                .to(donatrackExchange)
                .with(autenticacionRoutingPattern);
    }

    @Bean
    public Binding notificacionesDeadLetterBinding(
            @Qualifier("notificacionesDeadLetterQueue") Queue notificacionesDeadLetterQueue,
            @Qualifier("notificacionesDeadLetterExchange") DirectExchange notificacionesDeadLetterExchange
    ) {
        return BindingBuilder
                .bind(notificacionesDeadLetterQueue)
                .to(notificacionesDeadLetterExchange)
                .with(deadLetterRoutingKey());
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter jsonMessageConverter
    ) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter);
        return rabbitTemplate;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter jsonMessageConverter
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }

    private String deadLetterRoutingKey() {
        return notificacionesQueueName + ".dlq";
    }
}
