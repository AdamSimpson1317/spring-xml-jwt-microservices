package com.example.service_a.messaging.xml;

import com.example.service_a.generated.Message;
import com.example.service_a.service.XmlMarshallingService;

public class XmlMessageProducer {

    private final XmlMarshallingService marshallingService;

    public XmlMessageProducer(XmlMarshallingService marshallingService) {
        this.marshallingService = marshallingService;
    }

    public String createPayload(Message message) {
        return marshallingService.marshal(message);
    }

    // RabbitMQ version:

    // private final RabbitTemplate rabbitTemplate;

    // The constructor would also receive:
    // RabbitTemplate rabbitTemplate

    // Constructor would then assign:
    // this.rabbitTemplate = rabbitTemplate;

    // public void send(Message message) {
    //     String xml = createPayload(message);

    // public void send(Message message) {
    // String xml = createPayload(message);
    //
    // rabbitTemplate.convertAndSend(
    // RabbitMqXmlConfig.EXCHANGE,
    // RabbitMqXmlConfig.ROUTING_KEY,
    // xml);
    // }
}
