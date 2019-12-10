package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProcessorUtils {

    @Autowired
    private MessageFilteringConfig configuration;

    public boolean isPriceListToExclude(final BasePriceMessage message) {
        return !configuration.getExcludedPriceLists().contains(message.getPriceList());
    }

}
