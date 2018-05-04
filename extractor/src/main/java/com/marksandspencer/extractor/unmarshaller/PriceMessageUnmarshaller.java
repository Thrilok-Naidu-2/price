package com.marksandspencer.extractor.unmarshaller;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

@Component
public class PriceMessageUnmarshaller {

    @Resource(name = "messageClasses")
    private Map<String, Class> messageClasses;

    public PriceMessage unmarshal(final String message, final String topic) {
        final Class messageClass = getMessageClass(topic);
        final XStream xStream = XStreamFactory.buildXStream(messageClass);
        return (PriceMessage) xStream.fromXML(message);
    }

    private Class getMessageClass(final String topic) {
        final Class messageClass = messageClasses.get(topic);
        if (messageClass == null) {
            throw new RuntimeException("Message class could not be found for topic: " + topic);
        }
        return messageClass;
    }

}
