package ar.edu.utn.frba.dds.incentivos.config;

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
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@EnableRabbit
@Configuration
public class RabbitMQConfig {

    @Value("${donatrack.rabbit.exchange}")
    private String exchangeName;

    @Value("${donatrack.rabbit.incentivos.queue}")
    private String incentivosQueueName;

    @Value("${donatrack.rabbit.incentivos.dlq}")
    private String incentivosDeadLetterQueueName;

    @Value("${donatrack.rabbit.incentivos.dlx}")
    private String incentivosDeadLetterExchangeName;

    @Value("${donatrack.rabbit.routing.integracion-incentivos}")
    private String integracionIncentivosRoutingPattern;

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        return rabbitAdmin;
    }

    @Bean
    public TopicExchange donatrackExchange() {
        return ExchangeBuilder
                .topicExchange(exchangeName)
                .durable(true)
                .build();
    }

    @Bean
    public DirectExchange incentivosDeadLetterExchange() {
        return ExchangeBuilder
                .directExchange(incentivosDeadLetterExchangeName)
                .durable(true)
                .build();
    }

    @Bean
    public Queue incentivosQueue() {
        return QueueBuilder
                .durable(incentivosQueueName)
                .deadLetterExchange(incentivosDeadLetterExchangeName)
                .deadLetterRoutingKey(deadLetterRoutingKey())
                .build();
    }

    @Bean
    public Queue incentivosDeadLetterQueue() {
        return QueueBuilder
                .durable(incentivosDeadLetterQueueName)
                .build();
    }

    @Bean
    public Binding integracionIncentivosBinding(
            @Qualifier("incentivosQueue") Queue incentivosQueue,
            @Qualifier("donatrackExchange") TopicExchange donatrackExchange
    ) {
        return BindingBuilder
                .bind(incentivosQueue)
                .to(donatrackExchange)
                .with(integracionIncentivosRoutingPattern);
    }

    @Bean
    public Binding incentivosDeadLetterBinding(
            @Qualifier("incentivosDeadLetterQueue") Queue incentivosDeadLetterQueue,
            @Qualifier("incentivosDeadLetterExchange") DirectExchange incentivosDeadLetterExchange
    ) {
        return BindingBuilder
                .bind(incentivosDeadLetterQueue)
                .to(incentivosDeadLetterExchange)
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
        return incentivosQueueName + ".dlq";
    }
}
