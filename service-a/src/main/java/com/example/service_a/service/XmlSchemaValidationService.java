package com.example.service_a.service;

import com.example.service_a.exception.XmlSchemaValidationException;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.io.StringReader;

@Service
public class XmlSchemaValidationService {

    public void validate(String xml) {

        try {
            SchemaFactory schemaFactory =
                    SchemaFactory.newInstance(
                            XMLConstants.W3C_XML_SCHEMA_NS_URI
                    );

            Schema schema = schemaFactory.newSchema(
                    new ClassPathResource(
                            "xsd/message.xsd"
                    ).getFile()
            );

            Validator validator = schema.newValidator();

            validator.validate(
                    new StreamSource(
                            new StringReader(xml)
                    )
            );

        } catch (SAXException | IOException exception) {
            throw new XmlSchemaValidationException(
                    "XML does not match message schema",
                    exception
            );
        }
    }
}
