package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.handler.AbstractPriceMessageHandler;
import com.marksandspencer.extractor.handler.OutOfSequencePriceMessageHandler;
import com.marksandspencer.extractor.handler.PriceMessageHandler;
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

    @Bean
    public AbstractPriceMessageHandler priceMessageHandler() {
        return shouldProcessOutOfSequencePrices ? new OutOfSequencePriceMessageHandler() : new PriceMessageHandler();
    }
}
