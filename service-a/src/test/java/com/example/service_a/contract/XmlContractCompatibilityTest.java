package com.example.service_a.contract;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

public class XmlContractCompatibilityTest {

    @Test
    void shouldKeepServiceAAndServiceBMessageSchemasIdentical() throws IOException {

        Path serviceASchema = Path.of("src", "main", "resources", "xsd", "message.xsd");

        Path serviceBSchema = Path.of("..", "service-b", "src", "main", "resources", "xsd", "message.xsd");

        String serviceAContract = Files.readString(serviceASchema);

        String serviceBContract = Files.readString(serviceBSchema);

        assertEquals(serviceAContract, serviceBContract, "Service A and Service B message.xsd contracts have drifted");
    }
}
