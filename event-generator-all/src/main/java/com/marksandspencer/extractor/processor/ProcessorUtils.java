package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.domain.kafka.PriceHierarchy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProcessorUtils {

    @Autowired
    private MessageFilteringConfig configuration;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    public boolean isPriceListNotToExclude(final PriceHierarchy filteredPriceHierarchy) {
        logger.info("filteredPriceHierarchy.getNodeId()" + filteredPriceHierarchy.getNodeId());
        logger.info("configuration.getExcludedPriceLists().size" + configuration.getExcludedPriceLists().size());
        logger.info("configuration.getExcludedPriceLists().first elem" + configuration.getExcludedPriceLists().get(0));
        logger.info("configuration.getExcludedPriceLists().contains(filteredPriceHierarchy.getNodeId())" + configuration.getExcludedPriceLists().contains(filteredPriceHierarchy.getNodeId()));
        return !configuration.getExcludedPriceLists().contains(filteredPriceHierarchy.getNodeId());
    }

}
