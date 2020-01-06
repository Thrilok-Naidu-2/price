package com.marksandspencer.extractor.configuration;

import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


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
    @Profile("!test")
    public MongoClientURI mongoClientUri(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn()).applicationName(APP_NAME).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
    }

    @Bean
    @Profile("!test")
    public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        return new MongoClient(mongoClientUri(databaseConfig, securityConfig));
    }

    @Bean
    @Profile("test")
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        return MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn()).applicationName(TEST_APP_NAME).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
    }

    @Bean
    public CollectorRegistry collectorRegistry() {
        return CollectorRegistry.defaultRegistry;
    }


    /**
     * Servlet registration bean.
     *
     * @return the servlet registration bean
     */
    @Bean
    ServletRegistrationBean servletRegistrationBean() {
        DefaultExports.initialize();
        return new ServletRegistrationBean(new MetricsServlet(), "/metrics");
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:/contract/raml/responses/product.schema.json#/properties/product");
    }

}
