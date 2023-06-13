package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.validation.constraints.NotNull;


@EnableScheduling
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils.middleware"})
public class ApplicationConfig  {

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.filteredPriceEventsCollectionName}")
    private String filteredPriceEventsCollectionName;

    @NotNull
    @Value("${spring.data.mongodb.database}")
    private String database;

    public String getCollectionName() {
        return collectionName;
    }

    public String getFilteredPriceEventsCollectionName() {
        return filteredPriceEventsCollectionName;
    }

    public String getDatabase() {
        return database;
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");
    }

}
