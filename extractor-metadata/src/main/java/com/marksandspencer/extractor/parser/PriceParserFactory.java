package com.marksandspencer.extractor.parser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class PriceParserFactory {


    @Value("#{'${kafka.topic.i2789}'.split(',')}")
    private List<String> i2789Topics;

    @Autowired
    private RetailPriceParser retailPriceParser;

    public GenericPriceParser getParser(final String topic) {
        if (i2789Topics.contains(topic)) {
            return retailPriceParser;
        } else {
            throw new RuntimeException("Price parser not available for topic: " + topic);
        }
    }

}
