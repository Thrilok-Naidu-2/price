package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProcessorUtils {

    @Autowired
    private MessageFilteringConfig configuration;

    public boolean isMessageOnTopicToProcess(final PriceMessage message) {
        return !isPriceListToExclude(message);
    }

    private boolean isPriceListToExclude(final PriceMessage message) {
        return configuration.getExcludedPriceLists().contains(message.getPriceList());
    }


}
