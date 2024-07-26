package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.exception.PriceRuntimeExtractorException;
import com.marksandspencer.extractor.kafka.KafkaTopics;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Component;


@Component
public class PriceParserFactory {


    @Autowired
    private RetailPriceParser retailPriceParser;

    @Autowired
    private StorePriceParser storePriceParser;

    @Autowired
    KafkaTopics kafkaTopics;

    public GenericPriceParser getParser(final String topic) {
        if (kafkaTopics.getI0020().contains(topic)) {
            return retailPriceParser;
        } else if (kafkaTopics.getI0165().contains(topic)) {
            return storePriceParser;
        } else if (kafkaTopics.getI0036().contains(topic)) {
            return retailPriceParser;
        } else {
            throw new PriceRuntimeExtractorException("Price parser not available for topic:" + topic);
        }
    }

}
