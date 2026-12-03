package com.example.service_a.messaging.xml;

// RabbitMQ reference configuration.
//
// With Spring AMQP available:
//
// import org.springframework.amqp.core.Binding;
// import org.springframework.amqp.core.BindingBuilder;
// import org.springframework.amqp.core.DirectExchange;
// import org.springframework.amqp.core.Queue;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.amqp.core.QueueBuilder;
//
// @Configuration
public class RabbitMqXmlConfig {

    public static final String QUEUE = "xml-message-queue";
    public static final String EXCHANGE = "xml-message-exchange";
    public static final String ROUTING_KEY = "xml.message";
    public static final String DEAD_LETTER_EXCHANGE = "xml-message-dead-letter-exchange";

    public static final String DEAD_LETTER_QUEUE = "xml-message-dlq";

    public static final String DEAD_LETTER_ROUTING_KEY = "xml.message.failed";

    // @Bean
    // public Queue xmlMessageQueue() {
    //     return QueueBuilder
    //             .durable(QUEUE)
    //             .deadLetterExchange(DEAD_LETTER_EXCHANGE)
    //             .deadLetterRoutingKey(DEAD_LETTER_ROUTING_KEY)
    //             .build();
    // }

    // @Bean
    // public DirectExchange xmlMessageExchange() {
    //     return new DirectExchange(EXCHANGE);
    // }

    // @Bean
    // public Binding xmlMessageBinding(
    //         Queue xmlMessageQueue,
    //         DirectExchange xmlMessageExchange) {
    //
    //     return BindingBuilder
    //             .bind(xmlMessageQueue)
    //             .to(xmlMessageExchange)
    //             .with(ROUTING_KEY);
    // }

    // @Bean
    // public DirectExchange deadLetterExchange() {
    //     return new DirectExchange(DEAD_LETTER_EXCHANGE);
    // }

    // @Bean
    // public Queue deadLetterQueue() {
    //     return new Queue(DEAD_LETTER_QUEUE, true);
    // }

    // @Bean
    // public Binding deadLetterBinding(
    //         Queue deadLetterQueue,
    //         DirectExchange deadLetterExchange) {
    //
    //     return BindingBuilder
    //             .bind(deadLetterQueue)
    //             .to(deadLetterExchange)
    //             .with(DEAD_LETTER_ROUTING_KEY);
    // }
}
