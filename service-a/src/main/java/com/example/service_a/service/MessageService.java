package com.example.service_a.service;

import com.example.service_a.client.ServiceBClient;
import com.example.service_a.event.MessageProcessedEvent;
import com.example.service_a.generated.Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MessageService {

    private final XmlMarshallingService marshallingService;
    private final XmlUnmarshallingService unmarshallingService;
    private final ServiceBClient serviceBClient;
    private final CorrelationIdService correlationIdService;
    private final ApplicationEventPublisher eventPublisher;

    public MessageService(
            XmlMarshallingService marshallingService,
            XmlUnmarshallingService unmarshallingService,
            ServiceBClient serviceBClient,
            CorrelationIdService correlationIdService,
            ApplicationEventPublisher eventPublisher) {
        this.marshallingService = marshallingService;
        this.unmarshallingService = unmarshallingService;
        this.serviceBClient = serviceBClient;
        this.correlationIdService = correlationIdService;
        this.eventPublisher = eventPublisher;
    }

    public Message sendMessage(Message message) {
        String correlationId = correlationIdService.getCurrentCorrelationId();

        log.info("Sending message to Service B");

        String requestXml = marshallingService.marshal(message);
        String responseXml = serviceBClient.sendXml(requestXml, correlationId);

        log.info("Received response from Service B");

        Message response = unmarshallingService.unmarshal(responseXml);

        eventPublisher.publishEvent(new MessageProcessedEvent(message));

        return response;
    }
}
