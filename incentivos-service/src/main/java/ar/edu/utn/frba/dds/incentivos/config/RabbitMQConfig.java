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

    // ---------- Donación asignada ----------

    @Value("${donatrack.rabbit.incentivos.asignada.queue}")
    private String asignadaQueueName;

    @Value("${donatrack.rabbit.incentivos.asignada.dlq}")
    private String asignadaDeadLetterQueueName;

    @Value("${donatrack.rabbit.incentivos.asignada.dlx}")
    private String asignadaDeadLetterExchangeName;

    @Value("${donatrack.rabbit.routing.incentivos-asignada}")
    private String asignadaRoutingKey;

    // ---------- Donación registrada ----------

    @Value("${donatrack.rabbit.incentivos.registrada.queue}")
    private String registradaQueueName;

    @Value("${donatrack.rabbit.incentivos.registrada.dlq}")
    private String registradaDeadLetterQueueName;

    @Value("${donatrack.rabbit.incentivos.registrada.dlx}")
    private String registradaDeadLetterExchangeName;

    @Value("${donatrack.rabbit.routing.incentivos-registrada}")
    private String registradaRoutingKey;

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

    // ---------- Donación asignada ----------

    @Bean
    public DirectExchange asignadaDeadLetterExchange() {
        return ExchangeBuilder
                .directExchange(asignadaDeadLetterExchangeName)
                .durable(true)
                .build();
    }

    @Bean
    public Queue asignadaQueue() {
        return QueueBuilder
                .durable(asignadaQueueName)
                .deadLetterExchange(asignadaDeadLetterExchangeName)
                .deadLetterRoutingKey(deadLetterRoutingKey(asignadaQueueName))
                .build();
    }

    @Bean
    public Queue asignadaDeadLetterQueue() {
        return QueueBuilder
                .durable(asignadaDeadLetterQueueName)
                .build();
    }

    @Bean
    public Binding asignadaBinding(
            @Qualifier("asignadaQueue") Queue asignadaQueue,
            @Qualifier("donatrackExchange") TopicExchange donatrackExchange
    ) {
        return BindingBuilder
                .bind(asignadaQueue)
                .to(donatrackExchange)
                .with(asignadaRoutingKey);
    }

    @Bean
    public Binding asignadaDeadLetterBinding(
            @Qualifier("asignadaDeadLetterQueue") Queue asignadaDeadLetterQueue,
            @Qualifier("asignadaDeadLetterExchange") DirectExchange asignadaDeadLetterExchange
    ) {
        return BindingBuilder
                .bind(asignadaDeadLetterQueue)
                .to(asignadaDeadLetterExchange)
                .with(deadLetterRoutingKey(asignadaQueueName));
    }

    // ---------- Donación registrada ----------

    @Bean
    public DirectExchange registradaDeadLetterExchange() {
        return ExchangeBuilder
                .directExchange(registradaDeadLetterExchangeName)
                .durable(true)
                .build();
    }

    @Bean
    public Queue registradaQueue() {
        return QueueBuilder
                .durable(registradaQueueName)
                .deadLetterExchange(registradaDeadLetterExchangeName)
                .deadLetterRoutingKey(deadLetterRoutingKey(registradaQueueName))
                .build();
    }

    @Bean
    public Queue registradaDeadLetterQueue() {
        return QueueBuilder
                .durable(registradaDeadLetterQueueName)
                .build();
    }

    @Bean
    public Binding registradaBinding(
            @Qualifier("registradaQueue") Queue registradaQueue,
            @Qualifier("donatrackExchange") TopicExchange donatrackExchange
    ) {
        return BindingBuilder
                .bind(registradaQueue)
                .to(donatrackExchange)
                .with(registradaRoutingKey);
    }

    @Bean
    public Binding registradaDeadLetterBinding(
            @Qualifier("registradaDeadLetterQueue") Queue registradaDeadLetterQueue,
            @Qualifier("registradaDeadLetterExchange") DirectExchange registradaDeadLetterExchange
    ) {
        return BindingBuilder
                .bind(registradaDeadLetterQueue)
                .to(registradaDeadLetterExchange)
                .with(deadLetterRoutingKey(registradaQueueName));
    }

    // ---------- Conversión JSON y listeners (compartido por ambas colas) ----------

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

    private String deadLetterRoutingKey(String queueName) {
        return queueName + ".dlq";
    }
}
