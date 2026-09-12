package ar.edu.utn.frba.dds.logistica.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

	@Value("${donatrack.rabbit.exchange}")
	private String exchangeName;

	@Value("${donatrack.rabbit.logistica.queue}")
	private String logisticaQueueName;

	@Value("${donatrack.rabbit.routing.logistica-entrantes}")
	private String logisticaRoutingPattern;


	@Bean
	public MessageConverter jsonMessageConverter() {
		return new Jackson2JsonMessageConverter();
	}

	@Bean
	public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
		return new RabbitAdmin(connectionFactory);
	}

	@Bean
	public TopicExchange donatrackExchange() {
		return ExchangeBuilder.topicExchange(exchangeName).durable(true).build();
	}

	@Bean
	public Queue logisticaQueue() {
		return QueueBuilder.durable(logisticaQueueName).build();
	}

	@Bean
	public Binding logisticaBinding(
			@Qualifier("logisticaQueue") Queue logisticaQueue,
			@Qualifier("donatrackExchange") TopicExchange donatrackExchange
	) {
		return BindingBuilder.bind(logisticaQueue).to(donatrackExchange).with(logisticaRoutingPattern);
	}

}