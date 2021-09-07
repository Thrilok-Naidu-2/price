package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import io.prometheus.client.CollectorRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static java.util.concurrent.TimeUnit.MILLISECONDS;


@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils.middleware"})
public class ApplicationConfig implements WebMvcConfigurer {

    private static final String APP_NAME = "price-service-metadata";

    private static final String TEST_APP_NAME = "price-service-metadata-test";

    @Value("${spring.data.mongodb.priceMetadataCollectionName}")
    private String priceMetadataCollectionName;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    public String getPriceMetadataCollectionName() {
        return priceMetadataCollectionName;
    }

    @Bean
    public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
        return MongoClientSettings
                .builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
                .applyToSslSettings(builder -> builder.enabled(databaseConfig.isAzureConn()))
                .applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(
                        databaseConfig.getMaxConnectionIdleTimeInMs(), MILLISECONDS))
                .build();
    }

    @Bean
    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
        return MongoClients.create(mongoClientSettings(databaseConfig));
    }

    @Bean
    public CollectorRegistry collectorRegistry() {
        return CollectorRegistry.defaultRegistry;
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");
    }

}
