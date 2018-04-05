package com.marksandspencer.processor.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration("AssortmentListIndicatorConfig")
@ConfigurationProperties()
public class AssortmentListIndicatorConfig {

    private List<String> assortmentListIndicator;

    public List<String> getAssortmentListIndicator() {
        return assortmentListIndicator;
    }

    public void setAssortmentListIndicator(final List<String> assortmentListIndicator) {
        this.assortmentListIndicator = assortmentListIndicator;
    }
}
