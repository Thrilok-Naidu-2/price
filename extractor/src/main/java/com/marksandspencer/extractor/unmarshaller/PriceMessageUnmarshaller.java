package com.marksandspencer.extractor.unmarshaller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.I2789Message;
import com.marksandspencer.extractor.exception.PriceHandlerException;
import com.marksandspencer.extractor.exception.PriceRuntimeExtractorException;
import com.thoughtworks.xstream.XStream;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PriceMessageUnmarshaller {

    @Resource(name = "messageClasses")
    private Map<String, Class> messageClasses;

    ObjectMapper objectMapper;

    private XStream xStream;

    private XStream xStreamI0165;

    @Autowired
    public PriceMessageUnmarshaller(final ObjectMapper objectMapper, @Qualifier("genericPriceMessage") final  XStream xstream, @Qualifier("i0165Message") final XStream xstreamI0165) {
        this.objectMapper = objectMapper;
        this.xStream = xstream;
        this.xStreamI0165 = xstreamI0165;
    }


    public BasePriceMessage unmarshal(final String message, final String topic) {
        final Class messageClass = getMessageClass(topic);

        if (messageClass.getName().equals("com.marksandspencer.extractor.domain.kafka.I2789Message")) {
            try {
                BasePriceMessage basePriceMessage = objectMapper.readValue(message, I2789Message.class);
                return basePriceMessage;
            } catch (Exception e) {
                throw new PriceHandlerException("Message unsuccessfully read from Kafka due to invalid json.", e);
            }
        } else if (messageClass.getName().equals("com.marksandspencer.extractor.domain.kafka.I0165Message")) {
            return (BasePriceMessage) xStreamI0165.fromXML(message);
        } else {
            return (BasePriceMessage) xStream.fromXML(message);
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
