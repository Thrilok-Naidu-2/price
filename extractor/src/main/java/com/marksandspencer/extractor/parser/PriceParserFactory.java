package com.marksandspencer.extractor.parser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PriceParserFactory {

    @Value("${kafka.topic.i0020}")
    private String i0020Topic;

    @Value("${kafka.topic.i0165}")
    private String i0165Topic;

    @Value("${kafka.topic.i0036}")
    private String i0036Topic;

    @Autowired
    private RetailPriceParser retailPriceParser;

    @Autowired
    private StorePriceParser storePriceParser;

    public GenericPriceParser getParser(final String topic) {
        if (topic.equals(i0020Topic)) {
            return retailPriceParser;
        } else if (topic.equals(i0165Topic)) {
            return storePriceParser;
        } else if (topic.equals(i0036Topic)) {
            return retailPriceParser;
        } else {
            throw new RuntimeException("Price parser not available for topic: " + topic);
        }
    }

}
