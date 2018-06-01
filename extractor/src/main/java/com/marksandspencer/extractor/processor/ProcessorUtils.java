package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProcessorUtils {

    @Autowired
    private MessageFilteringConfig configuration;

    public boolean isMessageOnTopicToProcess(final PriceMessage message, final String topic) {
        return !isTopicToFilter(topic) || isPriceMessageToProcess(message);
    }

    private boolean isTopicToFilter(final String topic) {
        return configuration.getFilteredTopics().contains(topic);
    }

    private boolean isPriceMessageToProcess(final PriceMessage message) {
        return configuration.getAllowedPriceLists().contains(message.getPriceList());
    }


}
