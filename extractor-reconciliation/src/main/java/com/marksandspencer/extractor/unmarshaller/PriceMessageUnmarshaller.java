package com.marksandspencer.extractor.unmarshaller;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.exception.PriceRuntimeExtractorException;
import com.thoughtworks.xstream.XStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;
import javax.annotation.Resource;

@Component
public class PriceMessageUnmarshaller {

    private XStream xstream;

    private XStream xstreamI0165;

    @Autowired
    public PriceMessageUnmarshaller(@Qualifier("genericPriceMessage") final XStream xstream, @Qualifier("i0165Message") final XStream xstreamI0165) {
        this.xstream = xstream;
        this.xstreamI0165 = xstreamI0165;
    }

    @Resource(name = "messageClasses")
    private Map<String, Class> messageClasses;

    public PriceMessage unmarshal(final String message, final String topic) {
        final Class messageClass = getMessageClass(topic);
        if (messageClass.getName().equals("com.marksandspencer.extractor.domain.kafka.I0165Message")) {
            return (PriceMessage) xstreamI0165.fromXML(message);
        } else {
            return (PriceMessage) xstream.fromXML(message);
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
