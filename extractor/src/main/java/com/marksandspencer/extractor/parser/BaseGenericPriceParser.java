package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.persistence.Price;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public interface BaseGenericPriceParser<T extends BasePriceMessage> {
    List<Price> parse(T message, String topic, long offset);

}