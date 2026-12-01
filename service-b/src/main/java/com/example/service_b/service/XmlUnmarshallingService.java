package com.example.service_b.service;

import com.example.service_b.exception.InvalidMessageException;
import com.example.service_b.exception.MalformedXmlException;
import com.example.service_b.generated.Message;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import java.io.StringReader;
import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.sax.SAXSource;
import org.springframework.stereotype.Service;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

@Service
public class XmlUnmarshallingService {

    public Message unmarshal(String xml) {

        try {
            JAXBContext context = JAXBContext.newInstance(Message.class);

            Unmarshaller unmarshaller = context.createUnmarshaller();

            SAXParserFactory factory = SAXParserFactory.newInstance();

            factory.setNamespaceAware(true);

            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);

            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);

            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

            XMLReader xmlReader = factory.newSAXParser().getXMLReader();

            xmlReader.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");

            InputSource inputSource = new InputSource(new StringReader(xml));

            SAXSource source = new SAXSource(xmlReader, inputSource);

            Message message = (Message) unmarshaller.unmarshal(source);

            if (message.getContent() == null || message.getContent().isBlank()) {

                throw new InvalidMessageException("Message content is required");
            }

            return message;

        } catch (JAXBException | ParserConfigurationException | SAXException exception) {

            throw new MalformedXmlException("Failed to unmarshal XML", exception);
        }
    }
}
