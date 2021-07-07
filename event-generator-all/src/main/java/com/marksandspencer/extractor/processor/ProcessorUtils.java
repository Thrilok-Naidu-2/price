package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.domain.kafka.PriceHierarchy;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProcessorUtils {

    @Autowired
    private MessageFilteringConfig configuration;

    public boolean isPriceListNotToExclude(final PriceHierarchy filteredPriceHierarchy) {
        return !configuration.getExcludedPriceLists().contains(filteredPriceHierarchy.getNodeId());
    }

}
