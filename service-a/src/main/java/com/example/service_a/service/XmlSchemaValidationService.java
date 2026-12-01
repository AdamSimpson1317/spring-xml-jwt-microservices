package com.example.service_a.service;

import com.example.service_a.exception.MalformedXmlException;
import com.example.service_a.exception.XmlSchemaValidationException;
import java.io.IOException;
import java.io.StringReader;
import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

@Service
public class XmlSchemaValidationService {

    public void validate(String xml) {

        try {

            SAXParserFactory factory = SAXParserFactory.newInstance();

            factory.setNamespaceAware(true);

            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);

            try {
                factory.newSAXParser()
                        .parse(new InputSource(new StringReader(xml)), new org.xml.sax.helpers.DefaultHandler());
            } catch (SAXException exception) {
                throw new MalformedXmlException("Malformed XML", exception);
            }
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);

            schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");

            schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            Schema schema = schemaFactory.newSchema(new ClassPathResource("xsd/message.xsd").getFile());

            Validator validator = schema.newValidator();

            validator.validate(new StreamSource(new StringReader(xml)));

        } catch (SAXException | ParserConfigurationException | IOException exception) {
            throw new XmlSchemaValidationException("XML does not match message schema", exception);
        }
    }
}
