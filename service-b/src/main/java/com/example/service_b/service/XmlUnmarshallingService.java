package com.example.service_b.service;

import com.example.service_b.exception.InvalidMessageException;
import com.example.service_b.exception.MalformedXmlException;
import com.example.service_b.generated.Message;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import org.springframework.stereotype.Service;

import java.io.StringReader;

@Service
public class XmlUnmarshallingService {

    public Message unmarshal(String xml)
    {
        try {
            JAXBContext context = JAXBContext.newInstance(Message.class);

            Unmarshaller unmarshaller = context.createUnmarshaller();

            Message message = (Message) unmarshaller.unmarshal(new StringReader(xml));

            if(message.getContent() == null || message.getContent().isBlank()){
                throw new InvalidMessageException("Message content is required");
            }

            return message;

        } catch (JAXBException exception){
            throw new MalformedXmlException("Failed to unmarshal XML", exception);
        }
    }
}
