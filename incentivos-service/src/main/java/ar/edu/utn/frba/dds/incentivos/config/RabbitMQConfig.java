package ar.edu.utn.frba.dds.incentivos.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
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
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@EnableRabbit
@Configuration
public class RabbitMQConfig {

    @Value("${donatrack.rabbit.exchange}")
    private String notificacionesExchangeName;

    @Value("${donatrack.rabbit.exchange.integracion}")
    private String integracionExchangeName;

    @Value("${donatrack.rabbit.incentivos.queue}")
    private String incentivosQueueName;

    @Value("${donatrack.rabbit.routing.incentivos-entrantes}")
    private String incentivosRoutingPattern;

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        return rabbitAdmin;
    }

    @Bean
    public TopicExchange notificacionesExchange() {
        return ExchangeBuilder
                .topicExchange(notificacionesExchangeName)
                .durable(true)
                .build();
    }

    @Bean
    public TopicExchange integracionExchange() {
        return ExchangeBuilder
                .topicExchange(integracionExchangeName)
                .durable(true)
                .build();
    }

    @Bean
    public Queue incentivosQueue() {
        return QueueBuilder
                .durable(incentivosQueueName)
                .build();
    }

    @Bean
    public Binding incentivosIntegrationBinding(
            @Qualifier("incentivosQueue") Queue incentivosQueue,
            @Qualifier("integracionExchange") TopicExchange integracionExchange
    ) {
        return BindingBuilder
                .bind(incentivosQueue)
                .to(integracionExchange)
                .with(incentivosRoutingPattern);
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
        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();

        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        factory.setDefaultRequeueRejected(false);

        return factory;
    }
}