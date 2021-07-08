package com.marksandspencer.extractor.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class MessageFilteringConfig {

    @Value("#{'${messageFilters.excludedPriceLists}'.split(',')}")
    private List<String> excludedPriceLists;

    public List<String> getExcludedPriceLists() {
        return excludedPriceLists;
    }

    public void setExcludedPriceLists(List<String> excludedPriceLists) {
        this.excludedPriceLists = excludedPriceLists;
    }
}
