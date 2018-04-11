package com.marksandspencer.extractor.handler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PriceMessageHandlerFactory {

    @Value("${kafka.topic.i0020}")
    private String i0020Topic;

    @Value("${kafka.topic.i0165}")
    private String i0165Topic;

    @Value("${kafka.topic.i0036}")
    private String i0036Topic;

    @Autowired
    private RetailPriceMessageHandler retailPriceMessageHandler;

    @Autowired
    private StorePriceMessageHandler storePriceMessageHandler;

    public PriceMessageHandler getPriceMessageHandler(final String topic) {
        if (topic.equals(i0020Topic)) {
            return retailPriceMessageHandler;
        } else if (topic.equals(i0165Topic)) {
            return storePriceMessageHandler;
        } else if (topic.equals(i0036Topic)) {
            return retailPriceMessageHandler;
        } else {
            throw new RuntimeException("Price message handler not available for topic: " + topic);
        }
    }

}
