package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.persistence.Price;

public interface AbstractPriceProcessor {

    void processPrice(Price existingPrice, Price newPrice, String messageId);

}
