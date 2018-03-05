package com.marksandspencer.extractor.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration("AssortmentListIndicatorConfig")
@ConfigurationProperties()
public class AssortmentListIndicatorConfig {

    private  String assortmentListIndicator;

    public String getAssortmentListIndicator() {
        return assortmentListIndicator;
    }

    public void setAssortmentListIndicator(String assortmentListIndicator) {
        this.assortmentListIndicator = assortmentListIndicator;
    }
}
