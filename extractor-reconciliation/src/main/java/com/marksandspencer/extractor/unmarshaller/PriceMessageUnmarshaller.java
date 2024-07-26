package com.marksandspencer.extractor.unmarshaller;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.exception.PriceRuntimeExtractorException;
import com.thoughtworks.xstream.XStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

@Component
public class PriceMessageUnmarshaller {

    private XStream xStream;

    private XStream xStreamI0165;

    @Autowired
    public PriceMessageUnmarshaller(@Qualifier("genericPriceMessage") final XStream xStream, @Qualifier("i0165Message") final XStream xStreamI0165) {
        this.xStream = xStream;
        this.xStreamI0165 = xStreamI0165;
    }

    @Resource(name = "messageClasses")
    private Map<String, Class> messageClasses;

    public PriceMessage unmarshal(final String message, final String topic) {
        final Class messageClass = getMessageClass(topic);
        if (messageClass.getName().equals("com.marksandspencer.extractor.domain.kafka.I0165Message")) {
            return (PriceMessage) xStreamI0165.fromXML(message);
        } else {
            return (PriceMessage) xStream.fromXML(message);
        }
    }

    private Class getMessageClass(final String topic) {
        final Class messageClass = messageClasses.get(topic);
        if (messageClass == null) {
            throw new PriceRuntimeExtractorException("Message class could not be found for topic: " + topic);
        }
        return messageClass;
    }

}
