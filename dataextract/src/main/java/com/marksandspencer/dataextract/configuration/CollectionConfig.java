package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.dataextract.domain.PriceEnums;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

import static com.marksandspencer.dataextract.domain.PriceEnums.Group.MINIMUM_SELLING_PRICE;
import static com.marksandspencer.dataextract.domain.PriceEnums.Group.RETAIL;
import static com.marksandspencer.dataextract.domain.PriceEnums.Group.WHOLESALE;
import static com.marksandspencer.dataextract.domain.PriceEnums.Group.COSTPRICE;

@Configuration
public class CollectionConfig {

    @Value("${spring.data.mongodb.retailCollectionName}")
    private String retailCollectionName;

    @Value("${spring.data.mongodb.wholesaleCollectionName}")
    private String wholesaleCollectionName;

    @Value("${spring.data.mongodb.CostPriceCollectionName}")
    private String CostPriceCollectionName;

    @Bean
    public Map<PriceEnums.Group, String> collections() {
        final Map<PriceEnums.Group, String> collections = new HashMap<>();
        collections.put(RETAIL, retailCollectionName);
        collections.put(MINIMUM_SELLING_PRICE, retailCollectionName);
        collections.put(WHOLESALE, wholesaleCollectionName);
        collections.put(COSTPRICE, CostPriceCollectionName);

        return collections;
    }

}
