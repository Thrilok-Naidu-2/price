package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.processor.AbstractPriceUpdateProcessor;
import com.marksandspencer.extractor.processor.OutOfSequencePriceUpdateProcessor;
import com.marksandspencer.extractor.processor.PriceUpdateProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProcessorConfig {

    @Value("${shouldProcessOutOfSequencePrices}")
    private boolean shouldProcessOutOfSequencePrices;

    @Bean
    public AbstractPriceUpdateProcessor priceUpdateProcessor() {
        return shouldProcessOutOfSequencePrices ? new OutOfSequencePriceUpdateProcessor() : new PriceUpdateProcessor();
    }

}
