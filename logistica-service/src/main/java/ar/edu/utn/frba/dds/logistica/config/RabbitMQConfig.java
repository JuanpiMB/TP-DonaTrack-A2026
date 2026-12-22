package ar.edu.utn.frba.dds.logistica.config;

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

	// ---------- Donacion Asignada (Lo registra Donaciones)

	@Value("${donatrack.rabbit.logistica.asignada.queue}")
	private String asignadaQueueName;

	@Value("${donatrack.rabbit.logistica.asignada.dlq}")
	private String asignadaDeadLetterQueueName;

	@Value("${donatrack.rabbit.logistica.asignada.dlx}")
	private String asignadaDeadLetterExchangeName;

	@Value("${donatrack.rabbit.routing.logistica-entrantes}")
	private String asignadaRoutingKey;

	@Bean
	public TopicExchange donatrackExchange() {
		return ExchangeBuilder
				.topicExchange(exchangeName)
				.durable(true)
				.build();
	}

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

	// ---------- Conversión JSON (la usan el RabbitTemplate y los listeners que arma Spring Boot) ----------

	@Bean
	public MessageConverter jsonMessageConverter() {
		return new Jackson2JsonMessageConverter();
	}

	private String deadLetterRoutingKey(String queueName) {
		return queueName + ".dlq";
	}
}
