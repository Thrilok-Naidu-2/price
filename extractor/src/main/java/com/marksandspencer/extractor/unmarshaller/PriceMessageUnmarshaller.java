package com.marksandspencer.extractor.unmarshaller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.I2789Message;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.exception.PriceHandlerException;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

@Component
public class PriceMessageUnmarshaller {

    @Resource(name = "messageClasses")
    private Map<String, Class> messageClasses;

    ObjectMapper objectMapper;

    @Autowired
    public PriceMessageUnmarshaller(final ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }


    public BasePriceMessage unmarshal(final String message, final String topic) {
        final Class messageClass = getMessageClass(topic);

            if (messageClass.getName().equals("com.marksandspencer.extractor.domain.kafka.I2789Message")) {
                try {

                 //   String content = ((String) record.value()).toString();
                    BasePriceMessage basePriceMessage = objectMapper.readValue(message, I2789Message.class);
                    return basePriceMessage;
                } catch (Exception e) {
                    throw new PriceHandlerException("Message unsuccessfully read from Kafka due to invalid JSON.", e);
                }
            } else {
                final XStream xStream = XStreamFactory.buildXStream(messageClass);
                return (BasePriceMessage) xStream.fromXML(message);
            }



    }

    private Class getMessageClass(final String topic) {
        final Class messageClass = messageClasses.get(topic);
        if (messageClass == null) {
            throw new RuntimeException("Message class could not be found for topic: " + topic);
        }
        return messageClass;
    }

}
