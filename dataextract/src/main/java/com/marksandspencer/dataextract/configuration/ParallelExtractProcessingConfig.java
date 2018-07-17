package com.marksandspencer.dataextract.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "processing.parallelPriceExtract")
@Configuration
public class ParallelExtractProcessingConfig extends ChunkedProcessingConfig {

}
