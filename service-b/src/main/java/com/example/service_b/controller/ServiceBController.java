package com.example.service_b.controller;

import com.example.service_b.event.MessageProcessedEvent;
import com.example.service_b.generated.Message;
import com.example.service_b.service.XmlMarshallingService;
import com.example.service_b.service.XmlSchemaValidationService;
import com.example.service_b.service.XmlUnmarshallingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api")
public class ServiceBController {

    private final XmlUnmarshallingService xmlUnmarshallingService;
    private final XmlMarshallingService xmlMarshallingService;
    private final XmlSchemaValidationService xmlSchemaValidationService;
    private final ApplicationEventPublisher eventPublisher;

    public ServiceBController(
            XmlUnmarshallingService xmlUnmarshallingService,
            XmlMarshallingService xmlMarshallingService,
            XmlSchemaValidationService xmlSchemaValidationService,
            ApplicationEventPublisher eventPublisher) {
        this.xmlUnmarshallingService = xmlUnmarshallingService;
        this.xmlMarshallingService = xmlMarshallingService;
        this.xmlSchemaValidationService = xmlSchemaValidationService;
        this.eventPublisher = eventPublisher;
    }

    // Now have actuator doing this, so code is obsolete but
    // is there to show how to make own if needed
    //    @GetMapping("/status")
    //    public String getStatus() {
    //        return "Service B is running";
    //    }

    @Operation(
            summary = "Process an XML message",
            description = "Accepts an XML message, validates it against the XML schema, "
                    + "processes the message, and returns the processed XML response.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "XML message processed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid XML message"),
        @ApiResponse(responseCode = "401", description = "Invalid or expired authentication token")
    })
    @PostMapping(value = "/xml", consumes = MediaType.APPLICATION_XML_VALUE, produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> receiveXml(
            @RequestBody String xml, @RequestHeader("X-Correlation-Id") String correlationId) {

        log.info("Processing XML message");

        xmlSchemaValidationService.validate(xml);

        Message message = xmlUnmarshallingService.unmarshal(xml);

        message.setContent("Processed: " + message.getContent());

        String responseXml = xmlMarshallingService.marshal(message);

        eventPublisher.publishEvent(new MessageProcessedEvent(message));

        return ResponseEntity.ok()
                .header("X-Correlation-Id", correlationId)
                .contentType(MediaType.APPLICATION_XML)
                .body(responseXml);
    }
}
