package com.example.service_b.message.xml;

import com.example.service_b.generated.Message;
import com.example.service_b.service.XmlUnmarshallingService;

public class XmlMessageConsumer {

    private final XmlUnmarshallingService unmarshallingService;

    public XmlMessageConsumer(XmlUnmarshallingService unmarshallingService) {
        this.unmarshallingService = unmarshallingService;
    }

    // RabbitMQ version:
    // @RabbitListener(queues = "xml-message-queue")

    // With RabbitMQ enabled, if receive() throws an exception:
    //
    // 1. Spring AMQP retries message processing up to the configured max attempts.
    // 2. If all attempts fail, default-requeue-rejected=false prevents
    //    the message being placed straight back onto the normal queue.
    // 3. RabbitMQ dead-letters the rejected message.
    // 4. The queue's dead-letter configuration routes it to:
    //    xml-message-dead-letter-exchange
    // 5. Using routing key:
    //    xml.message.failed
    // 6. The failed message ends up in:
    //    xml-message-dlq

    public Message receive(String xml) {
        return unmarshallingService.unmarshal(xml);
    }
}
