package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProcessorUtils {

    @Autowired
    private MessageFilteringConfig configuration;

    public boolean isTopicToProcess(final String topic) {
        return configuration.getTopics().contains(topic);
    }

}
