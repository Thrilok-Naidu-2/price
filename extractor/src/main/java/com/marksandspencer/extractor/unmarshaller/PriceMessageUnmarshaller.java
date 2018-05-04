package com.marksandspencer.extractor.unmarshaller;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.kafka.I0036Message;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PriceMessageUnmarshaller {

    @Value("${kafka.topic.i0020}")
    private String i0020Topic;

    @Value("${kafka.topic.i0165}")
    private String i0165Topic;

    @Value("${kafka.topic.i0036}")
    private String i0036Topic;

    public PriceMessage unmarshal(final String message, final String topic) {
        final Class messageClass = getMessageClass(topic);
        final XStream xStream = XStreamFactory.buildXStream(messageClass);
        return (PriceMessage) xStream.fromXML(message);
    }

    private Class getMessageClass(final String topic) {
        if (topic.equals(i0020Topic)) {
            return I0020Message.class;
        } else if (topic.equals(i0036Topic)) {
            return I0036Message.class;
        } else if (topic.equals(i0165Topic)) {
            return I0165Message.class;
        } else {
            throw new RuntimeException("Message class could not be found for topic: " + topic);
        }
    }

}
