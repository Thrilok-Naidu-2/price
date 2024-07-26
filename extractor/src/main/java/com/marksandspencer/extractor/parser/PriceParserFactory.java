package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.exception.PriceRuntimeExtractorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PriceParserFactory {
    @Value("#{'${spring.kafka.topic.i0020}'.split(',')}")
    private List<String> i0020Topics;

    @Value("#{'${spring.kafka.topic.i2789}'.split(',')}")
    private List<String> i2789Topics;

    @Value("#{'${spring.kafka.topic.i0165}'.split(',')}")
    private List<String> i0165Topics;

    @Value("#{'${spring.kafka.topic.i0036}'.split(',')}")
    private List<String> i0036Topics;

    @Autowired
    private RetailPriceParser retailPriceParser;

    @Autowired
    private RetailPriceJsonParser retailPriceJsonParser;

    @Autowired
    private StorePriceParser storePriceParser;

    public BaseGenericPriceParser getParser(final String topic) {
        if (i0020Topics.contains(topic)) {
            return retailPriceParser;
        } else if (i2789Topics.contains(topic)) {
            return retailPriceJsonParser;
        } else if (i0165Topics.contains(topic)) {
            return storePriceParser;
        } else if (i0036Topics.contains(topic)) {
            return retailPriceParser;
        } else {
            throw new PriceRuntimeExtractorException("Price parser not available for topic: " + topic);
        }
    }

}
