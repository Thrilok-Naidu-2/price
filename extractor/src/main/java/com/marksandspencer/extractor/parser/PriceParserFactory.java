package com.marksandspencer.extractor.parser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PriceParserFactory {
    @Value("#{'${kafka.topic.i0020}'.split(',')}")
    private List<String> i0020Interface;

    @Value("#{'${kafka.topic.i0165}'.split(',')}")
    private List<String> i0165Interface;

    @Value("#{'${kafka.topic.i0036}'.split(',')}")
    private List<String> i0036Interface;

    @Autowired
    private RetailPriceParser retailPriceParser;

    @Autowired
    private StorePriceParser storePriceParser;

    public GenericPriceParser getParser(final String topic) {
        if (i0020Interface.contains(topic)) {
            return retailPriceParser;
        } else if (i0165Interface.contains(topic)) {
            return storePriceParser;
        } else if (i0036Interface.contains(topic)) {
            return retailPriceParser;
        } else {
            throw new RuntimeException("Price parser not available for topic: " + topic);
        }
    }

}
