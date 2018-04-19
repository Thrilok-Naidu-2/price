package com.marksandspencer.processor.configuration;

import com.marksandspencer.processor.domain.persistence.PriceEnums;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration("AssortmentListIndicatorConfig")
@ConfigurationProperties()
public class AssortmentListIndicatorConfig {

    private List<PriceEnums.AssortmentListIndicator> assortmentListIndicator;

    public List<PriceEnums.AssortmentListIndicator> getAssortmentListIndicator() {
        return assortmentListIndicator;
    }

    public void setAssortmentListIndicator(final List<PriceEnums.AssortmentListIndicator> assortmentListIndicator) {
        this.assortmentListIndicator = assortmentListIndicator;
    }
}
