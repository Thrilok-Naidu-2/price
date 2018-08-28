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
public class DatabaseConfig {

    @Value("${spring.data.mongodb.retailCollectionName}")
    private String retailCollectionName;

    @Value("${spring.data.mongodb.wholesaleCollectionName}")
    private String wholesaleCollectionName;

    @Value("${spring.data.mongodb.CostPriceCollectionName}")
    private String CostPriceCollectionName;

    @Value("${spring.data.mongodb.username:#{null}}")
    private String dbUsername;

    @Value("${spring.data.mongodb.password:#{null}}")
    private String dbPassword;

    @Value("${spring.data.mongodb.database}")
    private String dbName;

    @Value("${spring.data.mongodb.host}")
    private String host;

    @Value("${spring.data.mongodb.customClusterUrl:#{null}}")
    private String clusterUrl;

    @Bean
    public Map<PriceEnums.Group, String> collections() {
        final Map<PriceEnums.Group, String> collections = new HashMap<>();
        collections.put(RETAIL, retailCollectionName);
        collections.put(MINIMUM_SELLING_PRICE, retailCollectionName);
        collections.put(WHOLESALE, wholesaleCollectionName);
        collections.put(COSTPRICE, CostPriceCollectionName);

        return collections;
    }

    public String getDbUsername() {
        return dbUsername;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public String getDbName() {
        return dbName;
    }

    public String getHost() {
        return host;
    }

    public String getClusterUrl() {
        return clusterUrl;
    }
}
