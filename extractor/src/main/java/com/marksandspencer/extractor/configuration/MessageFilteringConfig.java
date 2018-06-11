package com.marksandspencer.extractor.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class MessageFilteringConfig {

    @Value("#{'${messageFilters.filteredTopics}'.split(',')}")
    private List<String> filteredTopics;

    @Value("#{'${messageFilters.allowedPriceLists}'.split(',')}")
    private List<String> allowedPriceLists;

    public List<String> getFilteredTopics() {
        return filteredTopics;
    }

    public void setFilteredTopics(List<String> filteredTopics) {
        this.filteredTopics = filteredTopics;
    }

    public List<String> getAllowedPriceLists() {
        return allowedPriceLists;
    }

    public void setAllowedPriceLists(List<String> allowedPriceLists) {
        this.allowedPriceLists = allowedPriceLists;
    }

}
